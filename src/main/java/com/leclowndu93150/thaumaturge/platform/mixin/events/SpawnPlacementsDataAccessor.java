package com.leclowndu93150.thaumaturge.platform.mixin.events;

import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.entity.SpawnPlacements$Data")
public interface SpawnPlacementsDataAccessor {
    @Accessor("heightMap")
    Heightmap.Types thaumaturge$getHeightMap();

    @Accessor("placement")
    SpawnPlacementType thaumaturge$getPlacement();

    @Accessor("predicate")
    SpawnPlacements.SpawnPredicate<?> thaumaturge$getPredicate();
}
