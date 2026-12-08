package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.entity.loot.DifficultyValue;
import com.leclowndu93150.thaumaturge.content.entity.loot.LabyrinthBoundCondition;
import com.leclowndu93150.thaumaturge.content.entity.loot.NoNearbyKinCondition;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredRegister;

public final class TTLootTypes {
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> CONDITIONS = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TTIds.MODID);

    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<LabyrinthBoundCondition>> LABYRINTH_BOUND = CONDITIONS.register("labyrinth_bound",
            () -> LabyrinthBoundCondition.MAP_CODEC);
    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<NoNearbyKinCondition>> NO_NEARBY_KIN = CONDITIONS.register("no_nearby_kin",
            () -> NoNearbyKinCondition.MAP_CODEC);

    public static final DeferredRegister<MapCodec<? extends ContextFloatProvider>> NUMBER_PROVIDERS = DeferredRegister.create(Registries.CONTEXT_FLOAT_PROVIDER_TYPE, TTIds.MODID);

    public static final DeferredHolder<MapCodec<? extends ContextFloatProvider>, MapCodec<DifficultyValue>> BY_DIFFICULTY = NUMBER_PROVIDERS.register("by_difficulty", () -> DifficultyValue.MAP_CODEC);

    private TTLootTypes() {}

    public static void register(IEventBus modBus) {
        CONDITIONS.register(modBus);
        NUMBER_PROVIDERS.register(modBus);
    }
}
