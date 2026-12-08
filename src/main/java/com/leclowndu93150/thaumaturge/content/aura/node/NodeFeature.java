package com.leclowndu93150.thaumaturge.content.aura.node;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class NodeFeature implements Feature {
    private static final int MAXIMUM_RISE = 4;

    public static final MapCodec<NodeFeature> CODEC = NodeFeatureConfig.CODEC.xmap(NodeFeature::new, NodeFeature::config);

    private final NodeFeatureConfig config;

    public NodeFeature(NodeFeatureConfig config) {
        this.config = config;
    }

    public NodeFeatureConfig config() {
        return this.config;
    }

    @Override
    public MapCodec<NodeFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        BlockPos start = level.getBlockState(origin.above()).isAir() ? origin.above() : origin;
        BlockPos raised = start.above(random.nextInt(MAXIMUM_RISE));
        BlockState raisedState = level.getBlockState(raised);
        BlockPos target = raisedState.isAir() || raisedState.canBeReplaced() ? raised : start;
        if (target.getY() > level.getMaxY()) {
            return false;
        }
        return NodeGenerator.createRandomNodeAt(level, target, random, config.silverwood(), config.eerie(), config.small(), config.specialRarity(), config.baseAura());
    }
}
