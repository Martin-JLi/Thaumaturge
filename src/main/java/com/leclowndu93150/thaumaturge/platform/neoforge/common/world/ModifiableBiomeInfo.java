package com.leclowndu93150.thaumaturge.platform.neoforge.common.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.minecraft.world.level.biome.Biome;

/**
 * Minimal NeoForge {@code ModifiableBiomeInfo}: the builder handed to NeoForge-shaped biome modifiers exposes Fabric's
 * modification contexts (NeoForge's own builder types have no Fabric equivalent).
 */
public final class ModifiableBiomeInfo {
    private ModifiableBiomeInfo() {}

    public static final class BiomeInfo {
        private BiomeInfo() {}

        public static final class Builder {
            private final BiomeSelectionContext selection;
            private final BiomeModificationContext context;

            Builder(BiomeSelectionContext selection, BiomeModificationContext context) {
                this.selection = selection;
                this.context = context;
            }

            public Biome getBiome() {
                return selection.getBiome();
            }

            public BiomeModificationContext.WeatherContext getClimateSettings() {
                return context.getWeather();
            }

            public BiomeModificationContext.EffectsContext getSpecialEffects() {
                return context.getEffects();
            }

            public BiomeModificationContext.GenerationSettingsContext getGenerationSettings() {
                return context.getGenerationSettings();
            }

            public BiomeModificationContext.MobSpawnSettingsContext getMobSpawnSettings() {
                return context.getMobSpawnSettings();
            }

            public BiomeModificationContext fabricContext() {
                return context;
            }
        }
    }
}
