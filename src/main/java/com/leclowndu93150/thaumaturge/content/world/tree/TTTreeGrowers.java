package com.leclowndu93150.thaumaturge.content.world.tree;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class TTTreeGrowers {
    public static final ResourceKey<Feature> GREATWOOD_TREE_GROWN = ResourceKey.create(Registries.FEATURE, TTIds.rl("greatwood_tree_grown"));
    public static final ResourceKey<Feature> SILVERWOOD_TREE_GROWN = ResourceKey.create(Registries.FEATURE, TTIds.rl("silverwood_tree_grown"));

    public static final TreeGrower GREATWOOD = new TreeGrower("thaumaturge:greatwood", WeightedList.of(), WeightedList.of(GREATWOOD_TREE_GROWN), WeightedList.of(), null);
    public static final TreeGrower SILVERWOOD = new TreeGrower("thaumaturge:silverwood", WeightedList.of(SILVERWOOD_TREE_GROWN), WeightedList.of(), WeightedList.of(), SILVERWOOD_TREE_GROWN);

    private TTTreeGrowers() {}

    public static void touch() {}
}
