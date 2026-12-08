package com.leclowndu93150.thaumaturge.platform.extensions;

/** Subset of NeoForge's {@code IBlockEntityExtension}, injected into {@link net.minecraft.world.level.block.entity.BlockEntity}. */
public interface IBlockEntityExtension {
    /**
     * Called when the block entity is first added to the level (via {@code LevelChunk#addAndRegisterBlockEntity}) or
     * right before the first block entity tick after its chunk was loaded.
     */
    default void onLoad() {}

    /** Called when the chunk holding this block entity is unloaded. */
    default void onChunkUnloaded() {}
}
