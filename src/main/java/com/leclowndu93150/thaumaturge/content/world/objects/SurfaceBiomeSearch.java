package com.leclowndu93150.thaumaturge.content.world.objects;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

public final class SurfaceBiomeSearch implements PlacementModifier {
    public static final SurfaceBiomeSearch INSTANCE = new SurfaceBiomeSearch();
    public static final MapCodec<SurfaceBiomeSearch> CODEC = MapCodec.unit(INSTANCE);
    private static final int CELL_CENTER = QuartPos.SIZE / 2;

    private SurfaceBiomeSearch() {}

    @Override
    public void modify(PlacementContext context, RandomSource random, BlockPos origin, Consumer<BlockPos> output) {
        Optional<PlacedFeature> feature = context.topFeature();
        if (feature.isEmpty()) {
            output.accept(origin);
            return;
        }
        int minX = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(origin.getX()));
        int minZ = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(origin.getZ()));
        for (int dx = CELL_CENTER; dx < SectionPos.SECTION_SIZE; dx += QuartPos.SIZE) {
            for (int dz = CELL_CENTER; dz < SectionPos.SECTION_SIZE; dz += QuartPos.SIZE) {
                int x = minX + dx;
                int z = minZ + dz;
                BlockPos surface = new BlockPos(x, context.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
                if (context.generator().getBiomeGenerationSettings(context.getLevel().getBiome(surface)).hasFeature(feature.get())) {
                    output.accept(surface);
                    return;
                }
            }
        }
    }

    @Override
    public MapCodec<SurfaceBiomeSearch> codec() {
        return CODEC;
    }
}
