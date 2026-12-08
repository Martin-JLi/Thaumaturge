package com.leclowndu93150.thaumaturge.platform;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.fml.SubscriberScanner;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.NeoForgeRegistries;

/**
 * Drives the NeoForge-style lifecycle on Fabric: event subscribers are discovered, mod-bus registration events are
 * posted at the points where NeoForge would post them, and game events are bridged from Fabric callbacks and mixins.
 */
public final class PlatformBootstrap {
    private PlatformBootstrap() {}

    /** Runs before any Thaumaturge registry class is touched. */
    public static void preInit() {
        NeoForgeRegistries.init();
        SubscriberScanner.scanAndRegister(TTIds.MODID);
    }

    /** Runs at the end of the main initializer. */
    public static void commonInit() {
        CommonLifecycle.init();
    }

    /** Runs from the client initializer. */
    public static void clientInit() {
        com.leclowndu93150.thaumaturge.platform.client.ClientLifecycle.init();
    }
}
