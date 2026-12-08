package com.leclowndu93150.thaumaturge.platform.neoforge.registries;

import com.leclowndu93150.thaumaturge.platform.neoforge.attachment.AttachmentType;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.crafting.IngredientType;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.world.BiomeModifier;
import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidType;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/**
 * Registries that only exist on NeoForge. They are recreated here as plain (unsynced) Fabric registries under the
 * "thaumaturge" namespace; {@link RegistrationHooks} forwards their entries to the matching Fabric systems.
 */
public final class NeoForgeRegistries {
    private static final Map<ResourceKey<?>, Registry<?>> BY_KEY = new HashMap<>();

    public static final Registry<AttachmentType<?>> ATTACHMENT_TYPES = create(Keys.ATTACHMENT_TYPES);
    public static final Registry<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS = create(Keys.BIOME_MODIFIER_SERIALIZERS);
    public static final Registry<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = create(Keys.ENTITY_DATA_SERIALIZERS);
    public static final Registry<FluidType> FLUID_TYPES = create(Keys.FLUID_TYPES);
    public static final Registry<IngredientType<?>> INGREDIENT_TYPES = create(Keys.INGREDIENT_TYPES);

    private NeoForgeRegistries() {}

    private static <T> Registry<T> create(ResourceKey<Registry<T>> key) {
        Registry<T> registry = FabricRegistryBuilder.create(key).buildAndRegister();
        BY_KEY.put(key, registry);
        return registry;
    }

    public static @Nullable Registry<?> byKey(ResourceKey<?> key) {
        return BY_KEY.get(key);
    }

    public static void init() {}

    public static final class Keys {
        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = key("attachment_types");
        public static final ResourceKey<Registry<MapCodec<? extends BiomeModifier>>> BIOME_MODIFIER_SERIALIZERS = key("biome_modifier_serializers");
        /** Datapack registry of NeoForge-style biome modifiers ({@code data/<ns>/thaumaturge/biome_modifier/}); see BiomeModifier. */
        public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS = BiomeModifier.REGISTRY_KEY;
        public static final ResourceKey<Registry<EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS = key("entity_data_serializers");
        public static final ResourceKey<Registry<FluidType>> FLUID_TYPES = key("fluid_type");
        public static final ResourceKey<Registry<IngredientType<?>>> INGREDIENT_TYPES = key("ingredient_serializer");

        private Keys() {}

        private static <T> ResourceKey<Registry<T>> key(String name) {
            return ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("thaumaturge", "neoforge/" + name));
        }
    }
}
