package com.leclowndu93150.thaumaturge.platform.neoforge.registries;

import com.leclowndu93150.thaumaturge.platform.neoforge.attachment.AttachmentType;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.crafting.IngredientType;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.core.Registry;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** Forwards entries of NeoForge-only registries to the corresponding Fabric API systems. */
final class RegistrationHooks {
    private RegistrationHooks() {}

    @SuppressWarnings("unchecked")
    private static void registerBiomeModifierType(Identifier id, Object codec) {
        com.leclowndu93150.thaumaturge.platform.neoforge.common.world.BiomeModifier.registerSerializer(id,
                (com.mojang.serialization.MapCodec<com.leclowndu93150.thaumaturge.platform.neoforge.common.world.BiomeModifier>) codec);
    }

    static void onRegister(ResourceKey<? extends Registry<?>> registry, Identifier id, Object value) {
        if (registry == NeoForgeRegistries.Keys.ATTACHMENT_TYPES) {
            ((AttachmentType<?>) value).bind(id);
        } else if (registry == NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS) {
            FabricEntityDataRegistry.register(id, (EntityDataSerializer<?>) value);
        } else if (registry == NeoForgeRegistries.Keys.INGREDIENT_TYPES) {
            ((IngredientType<?>) value).bind(id);
        } else if (registry == NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS) {
            registerBiomeModifierType(id, value);
        }
    }
}
