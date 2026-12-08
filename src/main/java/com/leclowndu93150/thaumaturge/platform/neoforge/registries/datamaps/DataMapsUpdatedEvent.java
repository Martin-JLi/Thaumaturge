package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

/** Fired on the game bus after a registry's data maps were reloaded (server) or received (client). */
public class DataMapsUpdatedEvent extends Event {
    private final RegistryAccess registryAccess;
    private final Registry<?> registry;
    private final UpdateCause cause;

    public DataMapsUpdatedEvent(RegistryAccess registryAccess, Registry<?> registry, UpdateCause cause) {
        this.registryAccess = registryAccess;
        this.registry = registry;
        this.cause = cause;
    }

    public RegistryAccess getRegistries() {
        return registryAccess;
    }

    public Registry<?> getRegistry() {
        return registry;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registry.key();
    }

    @SuppressWarnings("unchecked")
    public <T> void ifRegistry(ResourceKey<Registry<T>> type, Consumer<Registry<T>> consumer) {
        if (getRegistryKey() == type) {
            consumer.accept((Registry<T>) registry);
        }
    }

    public UpdateCause getCause() {
        return cause;
    }

    public enum UpdateCause {
        CLIENT_SYNC, SERVER_RELOAD
    }
}
