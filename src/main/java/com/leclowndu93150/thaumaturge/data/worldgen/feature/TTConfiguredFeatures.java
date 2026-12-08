package com.leclowndu93150.thaumaturge.data.worldgen.feature;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeFeature;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeFeatureConfig;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeGenerator;
import com.leclowndu93150.thaumaturge.content.manabean.ManaPodFeature;
import com.leclowndu93150.thaumaturge.content.world.crystal.CrystalClusterConfig;
import com.leclowndu93150.thaumaturge.content.world.crystal.CrystalClusterFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.CrimsonPortalFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.HilltopStonesFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.MagicalCaveBushFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.MagicalCavePondFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.ObsidianTotemFeature;
import com.leclowndu93150.thaumaturge.content.world.plant.MagicForestFloraConfig;
import com.leclowndu93150.thaumaturge.content.world.plant.MagicForestFloraFeature;
import com.leclowndu93150.thaumaturge.content.world.taint.TaintBiomeConfig;
import com.leclowndu93150.thaumaturge.content.world.taint.TaintBiomeFeature;
import com.leclowndu93150.thaumaturge.content.world.tree.TTTreeGrowers;
import com.leclowndu93150.thaumaturge.content.world.tree.crown.CrownFoliagePlacer;
import com.leclowndu93150.thaumaturge.content.world.tree.crown.CrownRule;
import com.leclowndu93150.thaumaturge.content.world.tree.crown.CrownShape;
import com.leclowndu93150.thaumaturge.content.world.tree.crown.CrownTrunkPlacer;
import com.leclowndu93150.thaumaturge.content.world.tree.crown.SpiderNestDecorator;
import com.leclowndu93150.thaumaturge.content.world.tree.silverwood.DetachedLeafPruner;
import com.leclowndu93150.thaumaturge.content.world.tree.silverwood.LeafCellFoliagePlacer;
import com.leclowndu93150.thaumaturge.content.world.tree.silverwood.ScatteredFlowersDecorator;
import com.leclowndu93150.thaumaturge.content.world.tree.silverwood.SilverwoodTrunkPlacer;
import com.leclowndu93150.thaumaturge.registry.TTBlockTags;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.TreePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.HugeBrownMushroomFeature;
import net.minecraft.world.level.levelgen.feature.HugeRedMushroomFeature;
import net.minecraft.world.level.levelgen.feature.NoOpFeature;
import net.minecraft.world.level.levelgen.feature.RandomBooleanSelectorFeature;
import net.minecraft.world.level.levelgen.feature.RandomSelectorFeature;
import net.minecraft.world.level.levelgen.feature.ReplaceBlockFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.VegetationPatchFeature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

public final class TTConfiguredFeatures {
    public static final ResourceKey<Feature> MAGIC_FOREST_BROWN_MUSHROOM = key("magic_forest_brown_mushroom");
    public static final ResourceKey<Feature> MAGIC_FOREST_RED_MUSHROOM = key("magic_forest_red_mushroom");
    public static final ResourceKey<Feature> GREATWOOD_TREE = key("greatwood_tree");
    public static final ResourceKey<Feature> GREATWOOD_TREE_GROWN = TTTreeGrowers.GREATWOOD_TREE_GROWN;
    public static final ResourceKey<Feature> SILVERWOOD_TREE = key("silverwood_tree");
    public static final ResourceKey<Feature> SILVERWOOD_TREE_GROWN = TTTreeGrowers.SILVERWOOD_TREE_GROWN;
    public static final ResourceKey<Feature> SILVERWOOD_TREE_CAVE = key("silverwood_tree_cave");
    public static final ResourceKey<Feature> BIG_MAGIC_TREE = key("big_magic_tree");
    public static final ResourceKey<Feature> MAGIC_FOREST_TREES = key("magic_forest_trees");
    public static final ResourceKey<Feature> TAINTED_LANDS_TREES = key("tainted_lands_trees");
    public static final ResourceKey<Feature> TAINT_BIOME = key("taint_biome");
    public static final ResourceKey<Feature> MAGIC_FOREST_FLORA = key("magic_forest_flora");
    public static final ResourceKey<Feature> MAGICAL_CAVE_GRASS = key("magical_cave_grass");
    public static final ResourceKey<Feature> MAGICAL_CAVE_AMBIENT_GRASS = key("magical_cave_ambient_grass");
    public static final ResourceKey<Feature> MAGICAL_CAVE_POND = key("magical_cave_pond");
    public static final ResourceKey<Feature> MAGICAL_CAVE_TREES = key("magical_cave_trees");
    public static final ResourceKey<Feature> MAGICAL_CAVE_GREATWOOD_TREE = key("magical_cave_greatwood_tree");
    public static final ResourceKey<Feature> MAGICAL_CAVE_BUSH = key("magical_cave_bush");
    public static final ResourceKey<Feature> MAGICAL_CAVE_MUSHROOMS = key("magical_cave_mushrooms");
    public static final ResourceKey<Feature> MAGICAL_CAVE_FLORA = key("magical_cave_flora");
    public static final ResourceKey<Feature> MAGICAL_CAVE_VISHROOM = key("magical_cave_vishroom");
    public static final ResourceKey<Feature> MAGICAL_CAVE_SHIMMERLEAF = key("magical_cave_shimmerleaf");
    public static final ResourceKey<Feature> MAGICAL_CAVE_CRYSTALS = key("magical_cave_crystals");
    public static final ResourceKey<Feature> MANA_PODS = key("mana_pods");
    public static final ResourceKey<Feature> CRYSTALS = key("crystals");
    public static final ResourceKey<Feature> NODES_WILD = key("nodes_wild");
    public static final ResourceKey<Feature> NODES_EERIE = key("nodes_eerie");
    public static final ResourceKey<Feature> OBSIDIAN_TOTEM = key("obsidian_totem");
    public static final ResourceKey<Feature> CRIMSON_PORTAL = key("crimson_portal");
    public static final ResourceKey<Feature> HILLTOP_STONES = key("hilltop_stones");
    public static final ResourceKey<Feature> ORE_CINNABAR = key("ore_cinnabar");
    public static final ResourceKey<Feature> ORE_QUARTZ = key("ore_quartz");
    public static final ResourceKey<Feature> ORE_AMBER = key("ore_amber");
    public static final ResourceKey<Feature> CINDERPEARL_PATCH = key("cinderpearl_patch");

    private static final int CROWN_TREE_BASE_HEIGHT = 11;
    private static final int CROWN_TREE_HEIGHT_SPREAD = 10;
    private static final int GREATWOOD_TRUNK_WIDTH = 2;
    private static final double GREATWOOD_HEIGHT_ATTENUATION = 0.618;
    private static final double GREATWOOD_BRANCH_SLOPE = 0.38;
    private static final double GREATWOOD_SCALE_WIDTH = 1.2;
    private static final float GREATWOOD_SPIDER_CHANCE = 0.125F;
    private static final double MAGIC_OAK_TRUNK_SHARE = 0.6618;
    private static final double MAGIC_OAK_BRANCH_SLOPE = 0.381;
    private static final double MAGIC_OAK_CROWN_WIDTH = 1.25;
    private static final int SILVERWOOD_NATURAL_MIN_HEIGHT = 8;
    private static final int SILVERWOOD_NATURAL_EXTRA_HEIGHT = 5;
    private static final int SILVERWOOD_GROWN_MIN_HEIGHT = 7;
    private static final int SILVERWOOD_GROWN_EXTRA_HEIGHT = 4;
    private static final float MAGIC_FOREST_SILVERWOOD_CHANCE = 1.0F / 18.0F;
    private static final float MAGIC_FOREST_GREATWOOD_CHANCE = 1.0F / 12.0F;
    private static final float TAINTED_LANDS_BIG_TREE_CHANCE = 1.0F / 8.0F;
    private static final float MAGICAL_CAVE_OAK_TREE_CHANCE = 0.70F;
    private static final float MAGICAL_CAVE_SILVERWOOD_CHANCE = 1.3F / 12.0F;
    private static final float MAGICAL_CAVE_GREATWOOD_CHANCE = MAGICAL_CAVE_SILVERWOOD_CHANCE;
    private static final float MAGICAL_CAVE_BROWN_MUSHROOM_CHANCE = 0.03F;
    private static final float MAGICAL_CAVE_RED_MUSHROOM_CHANCE = 0.025F;
    private static final float MAGICAL_CAVE_FLOWER_CHANCE = 0.12F;
    private static final int MAGICAL_CAVE_SILVERWOOD_BASE_HEIGHT = 6;
    private static final int MAGICAL_CAVE_SILVERWOOD_EXTRA_HEIGHT = 3;
    private static final int MAGICAL_CAVE_GREATWOOD_BASE_HEIGHT = 4;
    private static final int MAGICAL_CAVE_GREATWOOD_EXTRA_HEIGHT = 2;
    private static final int MAGICAL_CAVE_GREATWOOD_FOLIAGE_RADIUS = 2;
    private static final int MAGICAL_CAVE_GREATWOOD_FOLIAGE_HEIGHT = 3;
    private static final int MAGICAL_CAVE_CRYSTAL_ATTEMPTS = 1;
    private static final int MAGICAL_CAVE_CRYSTAL_MAX_TOTAL = 8;
    private static final int CAVE_GROUND_MIN_DEPTH = 1;
    private static final int CAVE_GROUND_MAX_DEPTH = 2;
    private static final int CAVE_GROUND_VERTICAL_RANGE = 5;
    private static final int CAVE_GROUND_MIN_RADIUS = 3;
    private static final int CAVE_GROUND_MAX_RADIUS = 6;
    private static final float CAVE_GROUND_EXTRA_EDGE_CHANCE = 0.3F;
    private static final int PATCH_XZ_SPREAD = 7;
    private static final int PATCH_Y_SPREAD = 3;
    private static final int MUSHROOM_PATCH_TRIES = 96;
    private static final int GRASS_PATCH_TRIES = 32;
    private static final int FLOWER_PATCH_TRIES = 64;
    private static final int TAINT_BIOME_MAX_CRUST_BLOBS = 2;
    private static final int TAINT_BIOME_MIN_CRUST_RADIUS = 1;
    private static final int TAINT_BIOME_MAX_CRUST_RADIUS = 2;
    private static final int TAINT_BIOME_GRASS_FIBRE_ATTEMPTS = 10;
    private static final int TAINT_BIOME_GENERAL_FIBRE_ATTEMPTS = 8;
    private static final int TAINT_BIOME_GROUND_SEARCH_DEPTH = 32;
    private static final int TAINT_BIOME_LANDMARK_RADIUS_CHUNKS = 4;
    private static final int TAINT_BIOME_LANDMARK_ATTEMPTS = 48;
    private static final int CRYSTAL_ATTEMPTS = 8;
    private static final int CRYSTAL_MAX_TOTAL = 64;
    private static final int CRYSTAL_BIOME_ASPECT_CHANCE = 3;
    private static final int FLORA_GRASS_ATTEMPTS = 3;
    private static final int FLORA_VISHROOM_ATTEMPTS = 5;
    private static final int FLORA_FLOWER_ATTEMPTS = 10;
    private static final int FLORA_HUGE_MUSHROOM_RARITY = 40;
    private static final int HUGE_MUSHROOM_FOLIAGE_RADIUS = 3;

    private TTConfiguredFeatures() {}

    private static ResourceKey<Feature> key(String path) {
        return ResourceKey.create(Registries.FEATURE, TTIds.rl(path));
    }

    private static Feature singleBlock(Block block) {
        return new SimpleBlockFeature(BlockStateProvider.of(block));
    }

    private static Holder<PlacedFeature> inline(Holder<Feature> feature) {
        return PlacementUtils.inlinePlaced(feature);
    }

    private static VegetationPatchFeature caveGround(HolderSet<Block> replaceable, Block ground) {
        return new VegetationPatchFeature(replaceable, BlockStateProvider.holderOf(ground), PlacementUtils.inlinePlaced(new NoOpFeature()), CaveSurface.FLOOR,
                UniformInt.of(CAVE_GROUND_MIN_DEPTH, CAVE_GROUND_MAX_DEPTH), 0.0F, CAVE_GROUND_VERTICAL_RANGE, 0.0F, UniformInt.of(CAVE_GROUND_MIN_RADIUS, CAVE_GROUND_MAX_RADIUS),
                CAVE_GROUND_EXTRA_EDGE_CHANCE);
    }

    private static TreeFeature crownTree(Block log, Block leaves, CrownShape shape, CrownRule rule, boolean absorbForeignLeaves, List<TreeDecorator> decorators, Holder<BlockStateProvider> belowTrunk) {
        CrownTrunkPlacer trunk = new CrownTrunkPlacer(CROWN_TREE_BASE_HEIGHT, CROWN_TREE_HEIGHT_SPREAD, 0, shape, rule);
        CrownFoliagePlacer foliage = new CrownFoliagePlacer(ConstantInt.ZERO, ConstantInt.ZERO, absorbForeignLeaves);
        return new TreeFeature.Builder(BlockStateProvider.of(log), trunk, BlockStateProvider.of(leaves), foliage, new TwoLayersFeatureSize(1, 0, 0), belowTrunk).ignoreVines().decorators(decorators)
                .build();
    }

    private static TreeFeature silverwoodTree(int minHeight, int extraHeight, boolean growNodes, boolean keepApart, Optional<Block> flower, Holder<BlockStateProvider> belowTrunk) {
        List<TreeDecorator> decorators = flower.<List<TreeDecorator>>map(block -> List.of(DetachedLeafPruner.INSTANCE, new ScatteredFlowersDecorator(block)))
                .orElseGet(() -> List.of(DetachedLeafPruner.INSTANCE));
        SilverwoodTrunkPlacer trunk = new SilverwoodTrunkPlacer(minHeight, extraHeight - 1, 0, growNodes, keepApart);
        TreeFeature.Builder builder = new TreeFeature.Builder(BlockStateProvider.of(TTBlocks.LOG_SILVERWOOD.get()), trunk, BlockStateProvider.of(TTBlocks.LEAVES_SILVERWOOD.get()),
                new LeafCellFoliagePlacer(ConstantInt.ZERO, ConstantInt.ZERO), new TwoLayersFeatureSize(1, 0, 0), belowTrunk);
        return builder.ignoreVines().decorators(decorators).build();
    }

    private static TreeFeature caveGreatwoodTree(Holder<BlockStateProvider> belowTrunk) {
        BlobFoliagePlacer foliage = new BlobFoliagePlacer(ConstantInt.of(MAGICAL_CAVE_GREATWOOD_FOLIAGE_RADIUS), ConstantInt.of(0), MAGICAL_CAVE_GREATWOOD_FOLIAGE_HEIGHT);
        StraightTrunkPlacer trunk = new StraightTrunkPlacer(MAGICAL_CAVE_GREATWOOD_BASE_HEIGHT, MAGICAL_CAVE_GREATWOOD_EXTRA_HEIGHT, 0);
        return new TreeFeature.Builder(BlockStateProvider.of(TTBlocks.LOG_GREATWOOD.get()), trunk, BlockStateProvider.of(TTBlocks.LEAVES_GREATWOOD.get()), foliage, new TwoLayersFeatureSize(1, 0, 1),
                belowTrunk).build();
    }

    private static Holder<PlacedFeature> patch(Holder<Feature> feature, int tries) {
        return PlacementUtils.inlinePlaced(feature, CountPlacement.of(tries), OffsetPlacement.ofTriangle(PATCH_XZ_SPREAD, PATCH_Y_SPREAD),
                BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE));
    }

    private static Holder<BlockStateProvider> mushroomCap(Block cap) {
        return BlockStateProvider.holderOf(cap.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false));
    }

    private static Holder<BlockStateProvider> mushroomStem() {
        return BlockStateProvider.holderOf(Blocks.MUSHROOM_STEM.defaultBlockState().setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false));
    }

    private static Feature hugeBrownMushroom(TagKey<Block> placeOn) {
        return new HugeBrownMushroomFeature(mushroomCap(Blocks.BROWN_MUSHROOM_BLOCK), mushroomStem(), HUGE_MUSHROOM_FOLIAGE_RADIUS, BlockPredicate.matchesTag(placeOn));
    }

    private static Feature hugeRedMushroom(TagKey<Block> placeOn) {
        return new HugeRedMushroomFeature(mushroomCap(Blocks.RED_MUSHROOM_BLOCK), mushroomStem(), HUGE_MUSHROOM_FOLIAGE_RADIUS, BlockPredicate.matchesTag(placeOn));
    }

    private static MagicForestFloraConfig.PlantPatch plantPatch(Block block, int attempts, int rarity) {
        return new MagicForestFloraConfig.PlantPatch(BlockStateProvider.holderOf(block), attempts, rarity);
    }

    private static NodeFeature node(boolean eerie) {
        return new NodeFeature(new NodeFeatureConfig(false, eerie, false, NodeGenerator.DEFAULT_SPECIAL_RARITY, NodeGenerator.DEFAULT_BASE_AURA));
    }

    private static CrystalClusterConfig.Entry crystal(ResourceKey<IAspect> aspect, Supplier<? extends Block> block) {
        return new CrystalClusterConfig.Entry(aspect, block.get());
    }

    private static ReplaceBlockFeature oreReplacement(Block stoneOre, Block deepslateOre) {
        BlockReplacement inStone = BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), stoneOre.defaultBlockState());
        BlockReplacement inDeepslate = BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), deepslateOre.defaultBlockState());
        return new ReplaceBlockFeature(List.of(inStone, inDeepslate));
    }

    public static void bootstrap(BootstrapContext<Feature> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<Feature> configured = context.lookup(Registries.FEATURE);
        Holder<BlockStateProvider> belowTrunk = context.lookup(Registries.BLOCK_STATE_PROVIDER).getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        registerSurfaceTrees(context, belowTrunk);
        registerCaveTrees(context, belowTrunk);
        registerForestSelectors(context, placed);
        registerTaintBiome(context);
        registerForestFlora(context, configured);
        registerCaveGround(context, configured);
        registerCaveVegetation(context, configured);
        registerStructures(context);
        registerCrystals(context);
        registerOres(context);
    }

    private static void registerSurfaceTrees(BootstrapContext<Feature> context, Holder<BlockStateProvider> belowTrunk) {
        Block greatwoodLog = TTBlocks.LOG_GREATWOOD.get();
        Block greatwoodLeaves = TTBlocks.LEAVES_GREATWOOD.get();
        CrownShape greatwoodShape = new CrownShape(GREATWOOD_TRUNK_WIDTH, GREATWOOD_HEIGHT_ATTENUATION, GREATWOOD_BRANCH_SLOPE, GREATWOOD_SCALE_WIDTH, true);
        List<TreeDecorator> greatwoodNest = List.of(new SpiderNestDecorator(GREATWOOD_SPIDER_CHANCE, greatwoodLog, greatwoodLeaves));
        context.register(GREATWOOD_TREE, crownTree(greatwoodLog, greatwoodLeaves, greatwoodShape, CrownRule.OPEN_AIR, false, greatwoodNest, belowTrunk));
        context.register(GREATWOOD_TREE_GROWN, crownTree(greatwoodLog, greatwoodLeaves, greatwoodShape, CrownRule.OPEN_AIR, false, List.of(), belowTrunk));
        CrownShape magicOakShape = new CrownShape(1, MAGIC_OAK_TRUNK_SHARE, MAGIC_OAK_BRANCH_SLOPE, MAGIC_OAK_CROWN_WIDTH, false);
        context.register(BIG_MAGIC_TREE, crownTree(Blocks.OAK_LOG, Blocks.OAK_LEAVES, magicOakShape, CrownRule.REPLACEABLE, true, List.of(), belowTrunk));
        Optional<Block> shimmerleaf = Optional.of(TTBlocks.PLANT_SHIMMERLEAF.get());
        context.register(SILVERWOOD_TREE, silverwoodTree(SILVERWOOD_NATURAL_MIN_HEIGHT, SILVERWOOD_NATURAL_EXTRA_HEIGHT, true, true, shimmerleaf, belowTrunk));
        context.register(SILVERWOOD_TREE_GROWN, silverwoodTree(SILVERWOOD_GROWN_MIN_HEIGHT, SILVERWOOD_GROWN_EXTRA_HEIGHT, true, false, Optional.empty(), belowTrunk));
    }

    private static void registerCaveTrees(BootstrapContext<Feature> context, Holder<BlockStateProvider> belowTrunk) {
        context.register(SILVERWOOD_TREE_CAVE,
                silverwoodTree(MAGICAL_CAVE_SILVERWOOD_BASE_HEIGHT, MAGICAL_CAVE_SILVERWOOD_EXTRA_HEIGHT, false, false, Optional.of(TTBlocks.PLANT_SHIMMERLEAF.get()), belowTrunk));
        context.register(MAGICAL_CAVE_GREATWOOD_TREE, caveGreatwoodTree(belowTrunk));
    }

    private static void registerForestSelectors(BootstrapContext<Feature> context, HolderGetter<PlacedFeature> placed) {
        Holder<PlacedFeature> silverwood = placed.getOrThrow(TTPlacedFeatures.SILVERWOOD_CHECKED);
        Holder<PlacedFeature> greatwood = placed.getOrThrow(TTPlacedFeatures.GREATWOOD_CHECKED);
        Holder<PlacedFeature> bigMagic = placed.getOrThrow(TTPlacedFeatures.BIG_MAGIC_CHECKED);
        context.register(MAGIC_FOREST_TREES, new RandomSelectorFeature(
                List.of(new WeightedPlacedFeature(silverwood, MAGIC_FOREST_SILVERWOOD_CHANCE), new WeightedPlacedFeature(greatwood, MAGIC_FOREST_GREATWOOD_CHANCE)), bigMagic));
        context.register(TAINTED_LANDS_TREES, new RandomSelectorFeature(List.of(new WeightedPlacedFeature(bigMagic, TAINTED_LANDS_BIG_TREE_CHANCE)), placed.getOrThrow(TreePlacements.OAK_CHECKED)));
    }

    private static void registerTaintBiome(BootstrapContext<Feature> context) {
        UniformInt crustRadius = UniformInt.of(TAINT_BIOME_MIN_CRUST_RADIUS, TAINT_BIOME_MAX_CRUST_RADIUS);
        context.register(TAINT_BIOME, new TaintBiomeFeature(new TaintBiomeConfig(TTBlocks.TAINT_CRUST.get(), TAINT_BIOME_MAX_CRUST_BLOBS, crustRadius, TAINT_BIOME_GRASS_FIBRE_ATTEMPTS,
                TAINT_BIOME_GENERAL_FIBRE_ATTEMPTS, TAINT_BIOME_GROUND_SEARCH_DEPTH, true, TAINT_BIOME_LANDMARK_RADIUS_CHUNKS, TAINT_BIOME_LANDMARK_ATTEMPTS)));
    }

    private static void registerForestFlora(BootstrapContext<Feature> context, HolderGetter<Feature> configured) {
        context.register(MAGIC_FOREST_BROWN_MUSHROOM, hugeBrownMushroom(BlockTags.HUGE_BROWN_MUSHROOM_CAN_PLACE_ON));
        context.register(MAGIC_FOREST_RED_MUSHROOM, hugeRedMushroom(BlockTags.HUGE_RED_MUSHROOM_CAN_PLACE_ON));
        List<MagicForestFloraConfig.PlantPatch> plants = List.of(plantPatch(Blocks.TALL_GRASS, 12, 1), plantPatch(Blocks.SHORT_GRASS, 10, 1), plantPatch(Blocks.FERN, 6, 1),
                plantPatch(Blocks.BROWN_MUSHROOM, 6, 4), plantPatch(Blocks.RED_MUSHROOM, 6, 8));
        HolderSet<Feature> hugeMushrooms = HolderSet.direct(configured.getOrThrow(MAGIC_FOREST_BROWN_MUSHROOM), configured.getOrThrow(MAGIC_FOREST_RED_MUSHROOM));
        HolderSet<Block> flowers = context.lookup(Registries.BLOCK).getOrThrow(TTBlockTags.MAGICAL_FOREST_FLOWERS);
        context.register(MAGIC_FOREST_FLORA, new MagicForestFloraFeature(new MagicForestFloraConfig(TTBlocks.GRASS_AMBIENT.get(), TTBlocks.PLANT_VISHROOM.get(), FLORA_GRASS_ATTEMPTS,
                FLORA_VISHROOM_ATTEMPTS, flowers, FLORA_FLOWER_ATTEMPTS, plants, hugeMushrooms, FLORA_HUGE_MUSHROOM_RARITY)));
    }

    private static void registerCaveGround(BootstrapContext<Feature> context, HolderGetter<Feature> configured) {
        HolderSet<Block> caveGround = context.lookup(Registries.BLOCK).getOrThrow(TTBlockTags.MAGICAL_CAVE_GROUND_REPLACEABLE);
        context.register(MAGICAL_CAVE_GRASS, caveGround(caveGround, Blocks.GRASS_BLOCK));
        context.register(MAGICAL_CAVE_AMBIENT_GRASS, caveGround(caveGround, TTBlocks.GRASS_AMBIENT.get()));
        context.register(MAGICAL_CAVE_POND, MagicalCavePondFeature.INSTANCE);
        context.register(MAGICAL_CAVE_MUSHROOMS,
                new RandomBooleanSelectorFeature(inline(configured.getOrThrow(TreeFeatures.HUGE_BROWN_MUSHROOM)), inline(configured.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM))));
    }

    private static void registerCaveVegetation(BootstrapContext<Feature> context, HolderGetter<Feature> configured) {
        List<WeightedPlacedFeature> caveTrees = List.of(new WeightedPlacedFeature(inline(configured.getOrThrow(SILVERWOOD_TREE_CAVE)), MAGICAL_CAVE_SILVERWOOD_CHANCE),
                new WeightedPlacedFeature(inline(configured.getOrThrow(MAGICAL_CAVE_GREATWOOD_TREE)), MAGICAL_CAVE_GREATWOOD_CHANCE),
                new WeightedPlacedFeature(inline(configured.getOrThrow(TreeFeatures.OAK)), MAGICAL_CAVE_OAK_TREE_CHANCE));
        context.register(MAGICAL_CAVE_TREES, new RandomSelectorFeature(caveTrees, inline(configured.getOrThrow(MAGICAL_CAVE_BUSH))));
        context.register(MAGICAL_CAVE_BUSH, MagicalCaveBushFeature.INSTANCE);
        List<WeightedPlacedFeature> caveFlora = List.of(
                new WeightedPlacedFeature(patch(configured.getOrThrow(VegetationFeatures.BROWN_MUSHROOM), MUSHROOM_PATCH_TRIES), MAGICAL_CAVE_BROWN_MUSHROOM_CHANCE),
                new WeightedPlacedFeature(patch(configured.getOrThrow(VegetationFeatures.RED_MUSHROOM), MUSHROOM_PATCH_TRIES), MAGICAL_CAVE_RED_MUSHROOM_CHANCE),
                new WeightedPlacedFeature(patch(configured.getOrThrow(VegetationFeatures.FLOWER_DEFAULT), FLOWER_PATCH_TRIES), MAGICAL_CAVE_FLOWER_CHANCE));
        context.register(MAGICAL_CAVE_FLORA, new RandomSelectorFeature(caveFlora, patch(configured.getOrThrow(VegetationFeatures.GRASS), GRASS_PATCH_TRIES)));
        context.register(MAGICAL_CAVE_VISHROOM, singleBlock(TTBlocks.PLANT_VISHROOM.get()));
        context.register(MAGICAL_CAVE_SHIMMERLEAF, singleBlock(TTBlocks.PLANT_SHIMMERLEAF.get()));
    }

    private static void registerStructures(BootstrapContext<Feature> context) {
        context.register(MANA_PODS, ManaPodFeature.INSTANCE);
        context.register(NODES_WILD, node(false));
        context.register(NODES_EERIE, node(true));
        context.register(OBSIDIAN_TOTEM, ObsidianTotemFeature.INSTANCE);
        context.register(CRIMSON_PORTAL, CrimsonPortalFeature.INSTANCE);
        context.register(HILLTOP_STONES, HilltopStonesFeature.INSTANCE);
    }

    private static void registerCrystals(BootstrapContext<Feature> context) {
        List<CrystalClusterConfig.Entry> entries = List.of(crystal(TTAspects.AER, TTBlocks.CRYSTAL_AER), crystal(TTAspects.IGNIS, TTBlocks.CRYSTAL_IGNIS),
                crystal(TTAspects.AQUA, TTBlocks.CRYSTAL_AQUA), crystal(TTAspects.TERRA, TTBlocks.CRYSTAL_TERRA), crystal(TTAspects.ORDO, TTBlocks.CRYSTAL_ORDO),
                crystal(TTAspects.PERDITIO, TTBlocks.CRYSTAL_PERDITIO));
        context.register(CRYSTALS, new CrystalClusterFeature(new CrystalClusterConfig(entries, CRYSTAL_ATTEMPTS, CRYSTAL_MAX_TOTAL, CRYSTAL_BIOME_ASPECT_CHANCE)));
        context.register(MAGICAL_CAVE_CRYSTALS,
                new CrystalClusterFeature(new CrystalClusterConfig(entries, MAGICAL_CAVE_CRYSTAL_ATTEMPTS, MAGICAL_CAVE_CRYSTAL_MAX_TOTAL, CRYSTAL_BIOME_ASPECT_CHANCE, true)));
    }

    private static void registerOres(BootstrapContext<Feature> context) {
        context.register(ORE_CINNABAR, oreReplacement(TTBlocks.ORE_CINNABAR.get(), TTBlocks.DEEPSLATE_ORE_CINNABAR.get()));
        context.register(ORE_QUARTZ, oreReplacement(TTBlocks.ORE_QUARTZ.get(), TTBlocks.DEEPSLATE_ORE_QUARTZ.get()));
        context.register(ORE_AMBER, oreReplacement(TTBlocks.ORE_AMBER.get(), TTBlocks.DEEPSLATE_ORE_AMBER.get()));
        context.register(CINDERPEARL_PATCH, singleBlock(TTBlocks.PLANT_CINDERPEARL.get()));
    }
}
