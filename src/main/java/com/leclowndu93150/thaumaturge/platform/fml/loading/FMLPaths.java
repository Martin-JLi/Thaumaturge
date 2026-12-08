package com.leclowndu93150.thaumaturge.platform.fml.loading;

import java.nio.file.Path;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

public enum FMLPaths {
    GAMEDIR(() -> FabricLoader.getInstance().getGameDir()), CONFIGDIR(() -> FabricLoader.getInstance().getConfigDir());

    private final Supplier<Path> path;

    FMLPaths(Supplier<Path> path) {
        this.path = path;
    }

    public Path get() {
        return path.get();
    }
}
