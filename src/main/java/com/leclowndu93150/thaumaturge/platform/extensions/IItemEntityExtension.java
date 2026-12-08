package com.leclowndu93150.thaumaturge.platform.extensions;

/**
 * Replaces NeoForge's public {@code ItemEntity#lifespan} field (fields cannot be injected), implemented by
 * {@code ItemEntityMixin}. The lifespan is initialised from {@code ItemStack#getEntityLifespan}, saved as
 * {@code Lifespan} and extended on expiry through {@link ExtensionHooks#itemExpireHandler}.
 */
public interface IItemEntityExtension {
    default int getLifespan() {
        throw new IllegalStateException("Implemented by ItemEntityMixin");
    }

    default void setLifespan(int lifespan) {
        throw new IllegalStateException("Implemented by ItemEntityMixin");
    }
}
