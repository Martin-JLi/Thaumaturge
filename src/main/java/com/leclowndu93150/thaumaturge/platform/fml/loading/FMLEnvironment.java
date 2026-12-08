package com.leclowndu93150.thaumaturge.platform.fml.loading;

import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import net.fabricmc.loader.api.FabricLoader;

public final class FMLEnvironment {
    private FMLEnvironment() {}

    public static boolean isProduction() {
        return !FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    public static Dist getDist() {
        return Dist.current();
    }
}
