package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import net.fabricmc.fabric.impl.lookup.block.ServerLevelCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Injected into {@link Level}: NeoForge's capability methods of {@code ILevelExtension}. */
public interface ILevelCapabilityExtension {
    private Level thaumaturge$self() {
        return (Level) this;
    }

    default <T, C extends @Nullable Object> @Nullable T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) {
        return cap.getCapability(thaumaturge$self(), pos, null, null, context);
    }

    default <T, C extends @Nullable Object> @Nullable T getCapability(BlockCapability<T, C> cap, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        return cap.getCapability(thaumaturge$self(), pos, state, blockEntity, context);
    }

    default <T> @Nullable T getCapability(BlockCapability<T, @Nullable Void> cap, BlockPos pos) {
        return cap.getCapability(thaumaturge$self(), pos, null, null, null);
    }

    /** Invalidates Fabric's cached block API lookups at the position (NeoForge invalidates capability caches). */
    default void invalidateCapabilities(BlockPos pos) {
        if (this instanceof ServerLevelCache cache) {
            cache.fabric_invalidateCache(pos.immutable());
        }
    }

    default void invalidateCapabilities(ChunkPos pos) {
        // Fabric's block API caches revalidate themselves on block entity and block state changes.
    }
}
