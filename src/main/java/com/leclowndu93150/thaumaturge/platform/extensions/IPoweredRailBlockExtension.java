package com.leclowndu93150.thaumaturge.platform.extensions;

/** NeoForge patch method on {@link net.minecraft.world.level.block.PoweredRailBlock}, implemented by {@code PoweredRailBlockMixin}. */
public interface IPoweredRailBlockExtension {
    /** {@return whether this is an activator rail (true) or a powered rail (false)} */
    default boolean isActivatorRail() {
        throw new IllegalStateException("Implemented by PoweredRailBlockMixin");
    }
}
