package com.leclowndu93150.thaumaturge.platform.fml.event.config;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.config.ModConfig;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;

public abstract class ModConfigEvent extends Event implements IModBusEvent {
    private final ModConfig config;

    ModConfigEvent(ModConfig config) {
        this.config = config;
    }

    public ModConfig getConfig() {
        return config;
    }

    /** Fired when a config is first loaded (from disk, or received from the server). */
    public static class Loading extends ModConfigEvent {
        public Loading(ModConfig config) {
            super(config);
        }
    }

    /** Fired when a loaded config changes (file edited, saved, or re-synced). May run off the main thread. */
    public static class Reloading extends ModConfigEvent {
        public Reloading(ModConfig config) {
            super(config);
        }
    }

    /** Fired when a config is unloaded (server configs on server stop or disconnect). */
    public static class Unloading extends ModConfigEvent {
        public Unloading(ModConfig config) {
            super(config);
        }
    }
}
