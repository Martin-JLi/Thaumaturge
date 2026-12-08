package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Duck interface mixed into {@link net.minecraft.world.item.Item} and {@link net.minecraft.world.level.material.Fluid}
 * to cache their component-less resource (NeoForge patches a {@code computeDefaultResource} method into both).
 */
@ApiStatus.Internal
public interface DefaultResourceCache {
    @Nullable
    Object thaumaturge$getDefaultResource();

    void thaumaturge$setDefaultResource(Object resource);
}
