package com.leclowndu93150.thaumaturge.platform.fml;

import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.platform.fml.config.ConfigTracker;
import com.leclowndu93150.thaumaturge.platform.fml.config.ModConfig;
import com.leclowndu93150.thaumaturge.platform.fml.loading.FMLEnvironment;
import com.leclowndu93150.thaumaturge.platform.fml.loading.FMLPaths;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.ModConfigSpec;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class ModContainer {
    private final net.fabricmc.loader.api.ModContainer fabric;

    public ModContainer(net.fabricmc.loader.api.ModContainer fabric) {
        this.fabric = fabric;
    }

    public String getModId() {
        return fabric.getMetadata().getId();
    }

    public String getVersion() {
        return fabric.getMetadata().getVersion().getFriendlyString();
    }

    public List<Path> getRootPaths() {
        return fabric.getRootPaths();
    }

    public Optional<Path> findPath(String file) {
        return fabric.findPath(file);
    }

    public net.fabricmc.loader.api.ModContainer fabric() {
        return fabric;
    }

    public IEventBus getEventBus() {
        return ModLoader.MOD_BUS;
    }

    public void registerConfig(ModConfig.Type type, ModConfigSpec spec) {
        registerConfig(type, spec, ModConfig.defaultConfigName(type, getModId()));
    }

    /**
     * Registers a config file. COMMON/STARTUP (and CLIENT on the client) files are loaded from {@code config/} right
     * away; SERVER files are loaded per world when the server starts.
     */
    public void registerConfig(ModConfig.Type type, ModConfigSpec spec, String fileName) {
        if (spec.isEmpty()) {
            return;
        }
        ModConfig config = new ModConfig(type, spec, this, fileName);
        ConfigTracker.register(config);
        boolean load = switch (type) {
            case COMMON, STARTUP -> true;
            case CLIENT -> FMLEnvironment.getDist() == Dist.CLIENT;
            case SERVER -> false;
        };
        if (load) {
            ConfigTracker.loadConfig(config, FMLPaths.CONFIGDIR.get());
        }
    }
}
