package com.leclowndu93150.thaumaturge.platform.neoforge.common.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/**
 * NeoForge-style data-driven biome modifier. Entries live in the {@code thaumaturge:biome_modifier} datapack registry
 * ({@code data/<ns>/thaumaturge/biome_modifier/*.json}); types are registered in {@link #TYPES}. When a world loads,
 * one Fabric {@link BiomeModifications} entry per phase applies every loaded modifier of that phase.
 *
 * <p>Built-in modifiers ({@link BiomeModifiers}) override {@code matches}/{@code modify}/{@code getPhase} directly.
 * NeoForge-shaped custom modifiers implement {@code modify(Holder, Phase, Builder)} and declare their single
 * {@link #phase()}: on Fabric a modifier runs in one phase only, whereas NeoForge calls it in every phase.
 */
public interface BiomeModifier {
    ResourceKey<Registry<MapCodec<? extends BiomeModifier>>> TYPES_KEY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("thaumaturge", "biome_modifier_type"));
    Registry<MapCodec<? extends BiomeModifier>> TYPES = FabricRegistryBuilder.create(TYPES_KEY).buildAndRegister();
    ResourceKey<Registry<BiomeModifier>> REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("thaumaturge", "biome_modifier"));
    Codec<BiomeModifier> DIRECT_CODEC = TYPES.byNameCodec().dispatch(BiomeModifier::codec, codec -> codec);

    MapCodec<? extends BiomeModifier> codec();

    /** NeoForge 26.1 shape. */
    default void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {}

    /** NeoForge 26.3 shape; defaults to the 26.1 one. */
    default void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        modify(biome, phase, builder);
    }

    /** The NeoForge phase in which a NeoForge-shaped modifier does its work. */
    default Phase phase() {
        return Phase.ADD;
    }

    default ModificationPhase getPhase() {
        return phase().fabric();
    }

    default boolean matches(BiomeSelectionContext context) {
        return true;
    }

    default void modify(BiomeSelectionContext selection, BiomeModificationContext context) {
        modify(selection.getRegistryAccess(), selection.getBiomeHolder(), phase(), new ModifiableBiomeInfo.BiomeInfo.Builder(selection, context));
    }

    static <T extends BiomeModifier> MapCodec<T> registerSerializer(Identifier id, MapCodec<T> codec) {
        Loader.init();
        if (!TYPES.containsKey(id)) {
            Registry.register(TYPES, id, codec);
        }
        return codec;
    }

    enum Phase {
        BEFORE_EVERYTHING(ModificationPhase.ADDITIONS), ADD(ModificationPhase.ADDITIONS), REMOVE(ModificationPhase.REMOVALS), MODIFY(ModificationPhase.REPLACEMENTS), AFTER_EVERYTHING(
                ModificationPhase.POST_PROCESSING);

        private final ModificationPhase fabric;

        Phase(ModificationPhase fabric) {
            this.fabric = fabric;
        }

        public ModificationPhase fabric() {
            return fabric;
        }
    }

    /** Registers the datapack registry and the per-phase Fabric biome modifications (once). */
    final class Loader {
        private static boolean initialized;

        private Loader() {}

        static synchronized void init() {
            if (initialized) {
                return;
            }
            initialized = true;
            DynamicRegistries.register(REGISTRY_KEY, DIRECT_CODEC);
            var modification = BiomeModifications.create(Identifier.fromNamespaceAndPath("thaumaturge", "datapack_biome_modifiers"));
            for (ModificationPhase phase : ModificationPhase.values()) {
                modification.add(phase, selection -> true, (selection, context) -> selection.getRegistryAccess().lookup(REGISTRY_KEY).ifPresent(registry -> {
                    for (BiomeModifier modifier : registry) {
                        if (modifier.getPhase() == phase && modifier.matches(selection)) {
                            modifier.modify(selection, context);
                        }
                    }
                }));
            }
        }
    }
}
