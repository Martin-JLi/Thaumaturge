package com.leclowndu93150.thaumaturge.platform.neoforge.common.world;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;

/**
 * NeoForge's stock biome modifiers with their JSON shapes, registered as Fabric biome modifier types
 * {@code thaumaturge:neoforge/<name>} (the {@code neoforge} namespace isn't ours to claim on Fabric).
 */
public final class BiomeModifiers {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final MapCodec<AddFeaturesBiomeModifier> ADD_FEATURES = RecordCodecBuilder
            .mapCodec(builder -> builder.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(AddFeaturesBiomeModifier::biomes),
                    PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(AddFeaturesBiomeModifier::features), Decoration.CODEC.fieldOf("step").forGetter(AddFeaturesBiomeModifier::step))
                    .apply(builder, AddFeaturesBiomeModifier::new));

    public static final MapCodec<RemoveFeaturesBiomeModifier> REMOVE_FEATURES = RecordCodecBuilder.mapCodec(builder -> builder
            .group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(RemoveFeaturesBiomeModifier::biomes), PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(RemoveFeaturesBiomeModifier::features),
                    Codec.<List<Decoration>, Decoration>either(Decoration.CODEC.listOf(), Decoration.CODEC)
                            .<Set<Decoration>>xmap(either -> either.map(Set::copyOf, Set::of), set -> set.size() == 1 ? Either.right(set.iterator().next()) : Either.left(List.copyOf(set)))
                            .optionalFieldOf("steps", EnumSet.allOf(Decoration.class)).forGetter(RemoveFeaturesBiomeModifier::steps))
            .apply(builder, RemoveFeaturesBiomeModifier::new));

    public static final MapCodec<AddSpawnsBiomeModifier> ADD_SPAWNS = RecordCodecBuilder.mapCodec(builder -> builder
            .group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(AddSpawnsBiomeModifier::biomes),
                    Codec.either(WeightedList.codec(SpawnerData.CODEC), Weighted.codec(SpawnerData.CODEC))
                            .xmap(either -> either.map(Function.identity(), WeightedList::<SpawnerData>of),
                                    list -> list.unwrap().size() == 1 ? Either.right(list.unwrap().getFirst()) : Either.left(list))
                            .fieldOf("spawners").forGetter(AddSpawnsBiomeModifier::spawners))
            .apply(builder, AddSpawnsBiomeModifier::new));

    public static final MapCodec<RemoveSpawnsBiomeModifier> REMOVE_SPAWNS = RecordCodecBuilder
            .mapCodec(
                    builder -> builder
                            .group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(RemoveSpawnsBiomeModifier::biomes),
                                    RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("entity_types").forGetter(RemoveSpawnsBiomeModifier::entityTypes))
                            .apply(builder, RemoveSpawnsBiomeModifier::new));

    public static final MapCodec<NoneBiomeModifier> NONE = MapCodec.unit(NoneBiomeModifier.INSTANCE);

    private BiomeModifiers() {}

    public static void init() {
        BiomeModifier.registerSerializer(id("add_features"), ADD_FEATURES);
        BiomeModifier.registerSerializer(id("remove_features"), REMOVE_FEATURES);
        BiomeModifier.registerSerializer(id("add_spawns"), ADD_SPAWNS);
        BiomeModifier.registerSerializer(id("remove_spawns"), REMOVE_SPAWNS);
        BiomeModifier.registerSerializer(id("none"), NONE);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("thaumaturge", "neoforge/" + path);
    }

    public record AddFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, Decoration step) implements BiomeModifier {
        @Override
        public ModificationPhase getPhase() {
            return ModificationPhase.ADDITIONS;
        }

        @Override
        public boolean matches(BiomeSelectionContext context) {
            return biomes.contains(context.getBiomeHolder());
        }

        @Override
        public void modify(BiomeSelectionContext selection, BiomeModificationContext context) {
            BiomeModificationContext.GenerationSettingsContext settings = context.getGenerationSettings();
            features.forEach(
                    holder -> holder.unwrapKey().ifPresentOrElse(key -> settings.addFeature(step, key), () -> LOGGER.warn("Biome modifier cannot add an inline placed feature on Fabric: {}", holder)));
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return ADD_FEATURES;
        }
    }

    public record RemoveFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, Set<Decoration> steps) implements BiomeModifier {
        public static RemoveFeaturesBiomeModifier allSteps(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features) {
            return new RemoveFeaturesBiomeModifier(biomes, features, EnumSet.allOf(Decoration.class));
        }

        @Override
        public ModificationPhase getPhase() {
            return ModificationPhase.REMOVALS;
        }

        @Override
        public boolean matches(BiomeSelectionContext context) {
            return biomes.contains(context.getBiomeHolder());
        }

        @Override
        public void modify(BiomeSelectionContext selection, BiomeModificationContext context) {
            BiomeModificationContext.GenerationSettingsContext settings = context.getGenerationSettings();
            features.forEach(holder -> holder.unwrapKey().ifPresent(key -> steps.forEach(step -> settings.removeFeature(step, key))));
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return REMOVE_FEATURES;
        }
    }

    public record AddSpawnsBiomeModifier(HolderSet<Biome> biomes, WeightedList<SpawnerData> spawners) implements BiomeModifier {
        public static AddSpawnsBiomeModifier singleSpawn(HolderSet<Biome> biomes, Weighted<SpawnerData> spawner) {
            return new AddSpawnsBiomeModifier(biomes, WeightedList.of(java.util.List.of(spawner)));
        }

        @Override
        public ModificationPhase getPhase() {
            return ModificationPhase.ADDITIONS;
        }

        @Override
        public boolean matches(BiomeSelectionContext context) {
            return biomes.contains(context.getBiomeHolder());
        }

        @Override
        public void modify(BiomeSelectionContext selection, BiomeModificationContext context) {
            for (Weighted<SpawnerData> spawner : spawners.unwrap()) {
                EntityType<?> type = spawner.value().type();
                context.getMobSpawnSettings().addSpawn(type.getCategory(), spawner.value(), spawner.weight());
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return ADD_SPAWNS;
        }
    }

    public record RemoveSpawnsBiomeModifier(HolderSet<Biome> biomes, HolderSet<EntityType<?>> entityTypes) implements BiomeModifier {
        @Override
        public ModificationPhase getPhase() {
            return ModificationPhase.REMOVALS;
        }

        @Override
        public boolean matches(BiomeSelectionContext context) {
            return biomes.contains(context.getBiomeHolder());
        }

        @Override
        public void modify(BiomeSelectionContext selection, BiomeModificationContext context) {
            context.getMobSpawnSettings().removeSpawns((category, data) -> entityTypes.contains(data.type().builtInRegistryHolder()));
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return REMOVE_SPAWNS;
        }
    }

    public enum NoneBiomeModifier implements BiomeModifier {
        INSTANCE;

        @Override
        public boolean matches(BiomeSelectionContext context) {
            return false;
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return NONE;
        }
    }
}
