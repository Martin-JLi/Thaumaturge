package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/** Injected into {@link Entity}: NeoForge's capability methods of {@code IEntityExtension}. */
public interface IEntityCapabilityExtension {
    default <T, C extends @Nullable Object> @Nullable T getCapability(EntityCapability<T, C> capability, C context) {
        return capability.getCapability((Entity) this, context);
    }

    default <T> @Nullable T getCapability(EntityCapability<T, @Nullable Void> capability) {
        return capability.getCapability((Entity) this, null);
    }
}
