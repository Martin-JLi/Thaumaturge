package com.leclowndu93150.thaumaturge.platform.fml.config;

import com.leclowndu93150.thaumaturge.platform.fml.ModContainer;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.ModConfigSpec;
import java.nio.file.Path;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

/** A registered config file of a mod; mirrors FML's {@code ModConfig}. */
public final class ModConfig {
    private final Type type;
    private final ModConfigSpec spec;
    private final String fileName;
    private final ModContainer container;

    public ModConfig(Type type, ModConfigSpec spec, ModContainer container, String fileName) {
        this.type = type;
        this.spec = spec;
        this.container = container;
        this.fileName = fileName;
    }

    public ModConfig(Type type, ModConfigSpec spec, ModContainer container) {
        this(type, spec, container, defaultConfigName(type, container.getModId()));
    }

    public static String defaultConfigName(Type type, String modId) {
        return String.format(Locale.ROOT, "%s-%s.toml", modId, type.extension());
    }

    public Type getType() {
        return type;
    }

    public String getFileName() {
        return fileName;
    }

    public ModConfigSpec getSpec() {
        return spec;
    }

    public String getModId() {
        return container.getModId();
    }

    public @Nullable LoadedConfig getLoadedConfig() {
        return spec.getLoadedConfig();
    }

    /** The file this config was last loaded from, or {@code null} if not loaded from disk. */
    public @Nullable Path getFullPath() {
        LoadedConfig loaded = getLoadedConfig();
        return loaded == null ? null : loaded.path();
    }

    public enum Type {
        COMMON, CLIENT, SERVER, STARTUP;

        public static final Type SYNCED = SERVER;

        public String extension() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
