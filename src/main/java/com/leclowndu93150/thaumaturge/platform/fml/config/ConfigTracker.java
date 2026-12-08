package com.leclowndu93150.thaumaturge.platform.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.FileWatcher;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.fml.event.config.ModConfigEvent;
import com.leclowndu93150.thaumaturge.platform.fml.loading.FMLPaths;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Loads, watches, saves and unloads TOML config files like FML's ConfigTracker: COMMON/CLIENT/STARTUP files live in
 * {@code config/}, SERVER files in {@code <world>/serverconfig/} (seeded from {@code defaultconfigs/}).
 */
public final class ConfigTracker {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ModConfig.Type, List<ModConfig>> CONFIGS = new EnumMap<>(ModConfig.Type.class);
    private static final Map<String, ModConfig> BY_FILE = new ConcurrentHashMap<>();
    /** Last content we wrote per file, so our own saves don't trigger a watcher reload. */
    private static final Map<Path, String> LAST_WRITTEN = new ConcurrentHashMap<>();
    private static final Set<Path> WATCHED = ConcurrentHashMap.newKeySet();

    static {
        for (ModConfig.Type type : ModConfig.Type.values()) {
            CONFIGS.put(type, new CopyOnWriteArrayList<>());
        }
    }

    private ConfigTracker() {}

    public static void register(ModConfig config) {
        if (BY_FILE.putIfAbsent(config.getFileName(), config) != null) {
            throw new IllegalStateException("Config file " + config.getFileName() + " is already registered");
        }
        CONFIGS.get(config.getType()).add(config);
    }

    public static List<ModConfig> getConfigs(ModConfig.Type type) {
        return List.copyOf(CONFIGS.get(type));
    }

    public static @Nullable ModConfig byFileName(String fileName) {
        return BY_FILE.get(fileName);
    }

    /** Loads (or creates) all configs of a type in {@code dir} and fires {@code ModConfigEvent.Loading}. */
    public static void loadConfigs(ModConfig.Type type, Path dir) {
        for (ModConfig config : CONFIGS.get(type)) {
            try {
                openConfig(config, dir.resolve(config.getFileName()));
            } catch (Exception e) {
                throw new RuntimeException("Failed to load config " + config.getFileName(), e);
            }
        }
    }

    public static void loadConfig(ModConfig config, Path dir) {
        try {
            openConfig(config, dir.resolve(config.getFileName()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config " + config.getFileName(), e);
        }
    }

    public static void loadDefaultServerConfigs() {
        for (ModConfig config : CONFIGS.get(ModConfig.Type.SERVER)) {
            CommentedConfig data = TomlFormat.newConcurrentConfig();
            config.getSpec().correct(data);
            config.getSpec().acceptConfig(new LoadedConfig(data, null, config));
            ModLoader.postEvent(new ModConfigEvent.Loading(config));
        }
    }

    public static void unloadConfigs(ModConfig.Type type) {
        for (ModConfig config : CONFIGS.get(type)) {
            LoadedConfig loaded = config.getLoadedConfig();
            if (loaded == null) {
                continue;
            }
            if (loaded.path() != null && WATCHED.remove(loaded.path())) {
                FileWatcher.defaultInstance().removeWatch(loaded.path());
            }
            config.getSpec().acceptConfig(null);
            ModLoader.postEvent(new ModConfigEvent.Unloading(config));
        }
    }

    private static void openConfig(ModConfig config, Path file) throws IOException {
        Files.createDirectories(file.getParent());
        if (Files.notExists(file) && config.getType() == ModConfig.Type.SERVER) {
            Path defaults = FMLPaths.GAMEDIR.get().resolve("defaultconfigs").resolve(config.getFileName());
            if (Files.exists(defaults)) {
                LOGGER.info("Copying default server config {} into the world", config.getFileName());
                Files.copy(defaults, file);
            }
        }
        CommentedConfig data = read(file);
        LoadedConfig loaded = new LoadedConfig(data, file, config);
        if (config.getSpec().correct(data) > 0 || Files.notExists(file)) {
            write(loaded);
        }
        config.getSpec().acceptConfig(loaded);
        ModLoader.postEvent(new ModConfigEvent.Loading(config));
        if (WATCHED.add(file)) {
            FileWatcher.defaultInstance().addWatch(file, () -> onFileChanged(config, file));
        }
    }

    private static CommentedConfig read(Path file) {
        CommentedConfig data = TomlFormat.newConcurrentConfig();
        if (Files.exists(file)) {
            try {
                TomlFormat.instance().createParser().parse(file, data, ParsingMode.REPLACE, com.electronwill.nightconfig.core.file.FileNotFoundAction.READ_NOTHING);
            } catch (Exception e) {
                LOGGER.warn("Config file {} could not be parsed, it will be reset to defaults", file, e);
                data = TomlFormat.newConcurrentConfig();
            }
        }
        return data;
    }

    private static void onFileChanged(ModConfig config, Path file) {
        LoadedConfig current = config.getLoadedConfig();
        if (current == null || !file.equals(current.path())) {
            return;
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            if (text.equals(LAST_WRITTEN.get(file))) {
                return;
            }
            CommentedConfig data = TomlFormat.newConcurrentConfig();
            TomlFormat.instance().createParser().parse(text, data, ParsingMode.REPLACE);
            LoadedConfig loaded = new LoadedConfig(data, file, config);
            if (config.getSpec().correct(data) > 0) {
                write(loaded);
            }
            LOGGER.debug("Config file {} changed, reloading", file);
            config.getSpec().acceptConfig(loaded);
            ModLoader.postEvent(new ModConfigEvent.Reloading(config));
        } catch (Exception e) {
            LOGGER.error("Failed to reload config file {}", file, e);
        }
    }

    static void save(LoadedConfig loaded) {
        if (loaded.path() != null) {
            write(loaded);
        }
        loaded.modConfig().getSpec().afterReload();
        ModLoader.postEvent(new ModConfigEvent.Reloading(loaded.modConfig()));
    }

    private static void write(LoadedConfig loaded) {
        Path path = loaded.path();
        if (path == null) {
            return;
        }
        String text = TomlFormat.instance().createWriter().writeToString(loaded.config());
        LAST_WRITTEN.put(path, text);
        TomlFormat.instance().createWriter().write(loaded.config(), path, WritingMode.REPLACE);
    }

    /** Serialized TOML of a loaded config, as sent to clients. */
    public static byte @Nullable [] serialize(ModConfig config) {
        LoadedConfig loaded = config.getLoadedConfig();
        if (loaded == null) {
            return null;
        }
        return TomlFormat.instance().createWriter().writeToString(loaded.config()).getBytes(StandardCharsets.UTF_8);
    }

    /** Applies a config received from the server (in memory only, never written to disk). */
    public static void acceptSyncedConfig(String fileName, byte[] contents) {
        ModConfig config = BY_FILE.get(fileName);
        if (config == null) {
            LOGGER.warn("Received unknown synced config {}", fileName);
            return;
        }
        CommentedConfig data = TomlFormat.instance().createParser().parse(new ByteArrayInputStream(contents));
        config.getSpec().correct(data);
        boolean wasLoaded = config.getSpec().isLoaded();
        config.getSpec().acceptConfig(new LoadedConfig(data, null, config));
        ModLoader.postEvent(wasLoaded ? new ModConfigEvent.Reloading(config) : new ModConfigEvent.Loading(config));
    }

    public static List<ModConfig> allConfigs() {
        List<ModConfig> all = new ArrayList<>();
        CONFIGS.values().forEach(all::addAll);
        return all;
    }
}
