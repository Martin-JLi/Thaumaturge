package com.leclowndu93150.thaumaturge.platform.neoforge.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A {@link BlockStateModel} whose parts depend on the level context.
 *
 * <p>On Fabric, the level-aware {@link #collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)}
 * is driven by the Fabric Renderer API ({@code FabricBlockStateModel#emitQuads}), which receives the same context.
 */
public interface DynamicBlockStateModel extends BlockStateModel {
    @Override
    @Deprecated
    default void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, Blocks.AIR.defaultBlockState(), random, parts);
    }

    void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts);

    /** Level-aware particle material; defaults to {@link #particleMaterial()}. */
    @Override
    default Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return particleMaterial();
    }

    /** Level-aware material flags (NeoForge shape); defaults to {@link #materialFlags()}. */
    default int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return materialFlags();
    }

    @Override
    default int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return materialFlags(level, pos, state);
    }

    @Override
    default void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
        boolean forceOpaque = ModelBlockRenderer.forceOpaque(Minecraft.getInstance().options.cutoutLeaves().get(), state);
        if (forceOpaque) {
            emitter.pushTransform(quad -> {
                quad.chunkLayer(ChunkSectionLayer.SOLID);
                return true;
            });
        }
        List<BlockStateModelPart> parts = new ArrayList<>();
        collectParts(level, pos, state, random, parts);
        for (BlockStateModelPart part : parts) {
            part.emitQuads(emitter, cullTest);
        }
        if (forceOpaque) {
            emitter.popTransform();
        }
    }
}
