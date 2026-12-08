package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.mojang.serialization.MapCodec;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.world.BiomeModifier;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredRegister;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.NeoForgeRegistries;

public final class TTBiomeModifierSerializers {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, TTIds.MODID);

    private TTBiomeModifierSerializers() {}

    public static void register(IEventBus bus) {
        BIOME_MODIFIER_SERIALIZERS.register(bus);
    }
}
