package com.leclowndu93150.thaumaturge.content.world.objects;

import com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

public final class ConfigRarityFilter implements PlacementFilter {
    public static final ConfigRarityFilter CRIMSON_PORTAL = new ConfigRarityFilter();
    public static final MapCodec<ConfigRarityFilter> CODEC = MapCodec.unit(CRIMSON_PORTAL);

    private ConfigRarityFilter() {}

    @Override
    public boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        int rarity = ThaumaturgeCommonConfig.CRIMSON_PORTAL_RARITY.get();
        return rarity > 0 && random.nextInt(rarity) == 0;
    }

    @Override
    public MapCodec<ConfigRarityFilter> codec() {
        return CODEC;
    }
}
