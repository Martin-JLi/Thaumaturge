package com.leclowndu93150.thaumaturge.platform.neoforge.registries;

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

public class RegistryBuilder<T> {
    private final ResourceKey<Registry<T>> key;
    private boolean sync;
    private @Nullable Identifier defaultKey;

    public RegistryBuilder(ResourceKey<Registry<T>> key) {
        this.key = key;
    }

    public RegistryBuilder<T> sync(boolean sync) {
        this.sync = sync;
        return this;
    }

    public RegistryBuilder<T> defaultKey(Identifier key) {
        this.defaultKey = key;
        return this;
    }

    public RegistryBuilder<T> defaultKey(ResourceKey<T> key) {
        return defaultKey(key.identifier());
    }

    public RegistryBuilder<T> maxId(int maxId) {
        return this;
    }

    public Registry<T> create() {
        if (defaultKey != null) {
            var builder = FabricRegistryBuilder.createDefaulted(key, defaultKey);
            if (sync) {
                builder.attribute(RegistryAttribute.SYNCED);
            }
            return builder.buildAndRegister();
        }
        var builder = FabricRegistryBuilder.create(key);
        if (sync) {
            builder.attribute(RegistryAttribute.SYNCED);
        }
        return builder.buildAndRegister();
    }
}
