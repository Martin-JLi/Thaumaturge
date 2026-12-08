package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.nbt.CompoundTag;

/**
 * Subset of NeoForge's {@code IEntityExtension}, injected into {@link net.minecraft.world.entity.Entity}.
 * The state-backed methods are implemented by {@code EntityMixin}; the defaults here only exist for compilation.
 */
public interface IEntityExtension {
    /** Arbitrary NBT persisted with the entity under the {@code NeoForgeData} key. */
    default CompoundTag getPersistentData() {
        throw new IllegalStateException("Implemented by EntityMixin");
    }

    /** Whether the rider of this entity may interact with (pick) it. */
    default boolean canRiderInteract() {
        return false;
    }

    /** {@return whether this entity is currently tracked by a level} */
    default boolean isAddedToLevel() {
        throw new IllegalStateException("Implemented by EntityMixin");
    }

    /** Called after the entity has been added to the level's tracked entities. */
    default void onAddedToLevel() {}

    /** Called after the entity has been removed from the level's tracked entities. */
    default void onRemovedFromLevel() {}
}
