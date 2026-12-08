package com.leclowndu93150.thaumaturge.platform.extensions;

/**
 * NeoForge patch methods on {@link net.minecraft.world.entity.Mob}, implemented by {@code MobMixin}.
 * A cancelled spawn (set from {@code FinalizeSpawnEvent}) is discarded by {@code EntityType#spawn}, refused by
 * {@code WorldGenRegion#addFreshEntity} and {@code ServerLevel#addFreshEntity}.
 */
public interface IMobExtension {
    default boolean isSpawnCancelled() {
        throw new IllegalStateException("Implemented by MobMixin");
    }

    /** @throws UnsupportedOperationException if the mob was already added to the level */
    default void setSpawnCancelled(boolean cancel) {
        throw new IllegalStateException("Implemented by MobMixin");
    }
}
