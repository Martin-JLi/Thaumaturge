package com.leclowndu93150.thaumaturge.platform.neoforge.client.model.standalone;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.resources.model.ModelDebugName;
import org.jetbrains.annotations.ApiStatus;

/**
 * A key to register and retrieve a standalone model. Backed by a Fabric {@link ExtraModelKey}; retrieve the baked
 * model with {@code ModelManager#getStandaloneModel(StandaloneModelKey)}.
 */
public final class StandaloneModelKey<T> {
    private final ModelDebugName name;
    private final ExtraModelKey<T> fabricKey;

    public StandaloneModelKey(ModelDebugName name) {
        this.name = name;
        this.fabricKey = ExtraModelKey.create(name::debugName);
    }

    public String getName() {
        return this.name.debugName();
    }

    @ApiStatus.Internal
    public ExtraModelKey<T> fabricKey() {
        return fabricKey;
    }

    @Override
    public String toString() {
        return "StandaloneModelKey[name=" + this.name.debugName() + ']';
    }
}
