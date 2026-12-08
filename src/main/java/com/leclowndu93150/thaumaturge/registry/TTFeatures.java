package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeFeature;
import com.leclowndu93150.thaumaturge.content.manabean.ManaPodFeature;
import com.leclowndu93150.thaumaturge.content.world.crystal.CrystalClusterFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.CrimsonPortalFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.HilltopStonesFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.MagicalCaveBushFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.MagicalCavePondFeature;
import com.leclowndu93150.thaumaturge.content.world.objects.ObsidianTotemFeature;
import com.leclowndu93150.thaumaturge.content.world.plant.MagicForestFloraFeature;
import com.leclowndu93150.thaumaturge.content.world.taint.TaintBiomeFeature;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredRegister;

public final class TTFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, TTIds.MODID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CrystalClusterFeature>> CRYSTAL_CLUSTER = FEATURES.register("crystal_cluster", () -> CrystalClusterFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MagicForestFloraFeature>> MAGIC_FOREST_FLORA = FEATURES.register("magic_forest_flora",
            () -> MagicForestFloraFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ManaPodFeature>> MANA_PODS = FEATURES.register("mana_pods", () -> ManaPodFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<NodeFeature>> NODE = FEATURES.register("node", () -> NodeFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<ObsidianTotemFeature>> OBSIDIAN_TOTEM = FEATURES.register("obsidian_totem", () -> ObsidianTotemFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CrimsonPortalFeature>> CRIMSON_PORTAL = FEATURES.register("crimson_portal", () -> CrimsonPortalFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<HilltopStonesFeature>> HILLTOP_STONES = FEATURES.register("hilltop_stones", () -> HilltopStonesFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MagicalCavePondFeature>> MAGICAL_CAVE_POND = FEATURES.register("magical_cave_pond", () -> MagicalCavePondFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MagicalCaveBushFeature>> MAGICAL_CAVE_BUSH = FEATURES.register("magical_cave_bush", () -> MagicalCaveBushFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<TaintBiomeFeature>> TAINT_BIOME = FEATURES.register("taint_biome", () -> TaintBiomeFeature.CODEC);

    private TTFeatures() {}

    public static void register(IEventBus modBus) {
        FEATURES.register(modBus);
    }
}
