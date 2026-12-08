package com.leclowndu93150.thaumaturge.data;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthEncounter;
import com.leclowndu93150.thaumaturge.api.recipe.Blueprint;
import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanEntry;
import com.leclowndu93150.thaumaturge.api.spell.affinity.AspectAffinity;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.LabyrinthDefinition;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.RoomType;
import com.leclowndu93150.thaumaturge.content.eldritch.site.ObeliskSite;
import com.leclowndu93150.thaumaturge.content.infusion.instability.InstabilityOutcome;
import com.leclowndu93150.thaumaturge.content.pech.PechTradeTable;
import com.leclowndu93150.thaumaturge.data.damagetype.TTDamageTypeBootstrap;
import com.leclowndu93150.thaumaturge.data.datamap.AuraModifierProvider;
import com.leclowndu93150.thaumaturge.data.datamap.ChampionWhitelistProvider;
import com.leclowndu93150.thaumaturge.data.datamap.InfusionModifierProvider;
import com.leclowndu93150.thaumaturge.data.datamap.SmelterStatsProvider;
import com.leclowndu93150.thaumaturge.data.datamap.EntityAspectsProvider;
import com.leclowndu93150.thaumaturge.data.datamap.FocusTierProvider;
import com.leclowndu93150.thaumaturge.data.datamap.CrystalTrimMaterialProvider;
import com.leclowndu93150.thaumaturge.data.datamap.TrimMaterialBonusProvider;
import com.leclowndu93150.thaumaturge.data.trim.TTTrimBootstrap;
import com.leclowndu93150.thaumaturge.data.trade.TTVillagerTradeBootstrap;
import com.leclowndu93150.thaumaturge.data.tag.TTVillagerTradeTagsProvider;
import com.leclowndu93150.thaumaturge.data.datamap.FuelValuesProvider;
import com.leclowndu93150.thaumaturge.data.datamap.GolemAccessoryItemProvider;
import com.leclowndu93150.thaumaturge.data.datamap.InfernalBonusProvider;
import com.leclowndu93150.thaumaturge.data.datamap.StrippingProvider;
import com.leclowndu93150.thaumaturge.data.datamap.TaintedProfileProvider;
import com.leclowndu93150.thaumaturge.data.infusion.InstabilityOutcomeBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthDefinitionBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthEncounterBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthProcessorBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthRoomBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthRoomProvider;
import com.leclowndu93150.thaumaturge.data.labyrinth.ObeliskSiteBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.SparseTemplateProvider;
import com.leclowndu93150.thaumaturge.data.labyrinth.TTLabyrinthRoomTagsProvider;
import com.leclowndu93150.thaumaturge.data.lang.TTEnglishProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTBlockLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTEntityRewardLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTEquipmentLootSubProvider;
import com.leclowndu93150.thaumaturge.data.model.TTEquipmentAssetProvider;
import com.leclowndu93150.thaumaturge.data.sound.TTSoundDefinitionsProvider;
import com.leclowndu93150.thaumaturge.data.spell.AffinityBootstrap;
import com.leclowndu93150.thaumaturge.data.spell.SpellPartBootstrap;
import com.leclowndu93150.thaumaturge.data.loot.TTEntityLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTTaintedLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTGameplayLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTGlobalLootModifierProvider;
import com.leclowndu93150.thaumaturge.data.model.TTModelProvider;
import com.leclowndu93150.thaumaturge.data.recipe.TTRecipeProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTBiomeTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTBlockTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTDamageTypeTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTEntityTypeTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTFluidTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTItemTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTMobEffectTagsProvider;
import com.leclowndu93150.thaumaturge.data.worldgen.aspect.AspectBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.biome.TTBiomeModifiers;
import com.leclowndu93150.thaumaturge.data.worldgen.biome.TTBiomes;
import com.leclowndu93150.thaumaturge.data.worldgen.blueprint.BlueprintBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.dimension.OuterLandsBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.feature.TTConfiguredFeatures;
import com.leclowndu93150.thaumaturge.data.worldgen.feature.TTPlacedFeatures;
import com.leclowndu93150.thaumaturge.data.worldgen.feature.TTStructureBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.pech.PechTradeBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.research.CategoryBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.scan.ScanEntryBootstrap;
import com.leclowndu93150.thaumaturge.platform.datagen.RegistryEntriesProvider;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.world.BiomeModifier;
import java.util.List;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import java.util.Set;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.NeoForgeRegistries;
import com.leclowndu93150.thaumaturge.data.tag.TTStructureTagsProvider;

/**
 * Fabric datagen entrypoint ({@code fabric-datagen}). Replaces NeoForge's {@code GatherDataRegistryEntriesEvent} /
 * {@code GatherDataEvent.Client}: datapack registry entries are bootstrapped through {@link #buildRegistry} (world layer) and
 * {@link #buildReloadableRegistry} (loot tables) and written by {@link RegistryEntriesProvider}; everything else is a
 * regular provider in the mod's pack.
 */
public final class TTDataGenerators implements DataGeneratorEntrypoint {
    @Override
    public void buildRegistry(RegistrySetBuilder registries) {
        registries.add(IAspect.REGISTRY_KEY, AspectBootstrap::bootstrap).add(IResearchCategory.REGISTRY_KEY, CategoryBootstrap::bootstrap).add(ScanEntry.REGISTRY_KEY, ScanEntryBootstrap::bootstrap)
                .add(PechTradeTable.REGISTRY_KEY, PechTradeBootstrap::bootstrap).add(Blueprint.REGISTRY_KEY, BlueprintBootstrap::bootstrap)
                .add(Registries.DAMAGE_TYPE, TTDamageTypeBootstrap::bootstrap).add(Registries.FEATURE, TTConfiguredFeatures::bootstrap).add(Registries.PLACED_FEATURE, TTPlacedFeatures::bootstrap)
                .add(Registries.BIOME, TTBiomes::bootstrap).add(Registries.DIMENSION_TYPE, OuterLandsBootstrap::bootstrapTypes).add(Registries.LEVEL_STEM, OuterLandsBootstrap::bootstrapStems)
                .add(Registries.STRUCTURE, TTStructureBootstrap::bootstrapStructures).add(Registries.STRUCTURE_SET, TTStructureBootstrap::bootstrapSets)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TTBiomeModifiers::bootstrap).add(SpellPart.REGISTRY_KEY, SpellPartBootstrap::bootstrap)
                .add(AspectAffinity.REGISTRY_KEY, AffinityBootstrap::bootstrap).add(Registries.PROCESSOR_LIST, LabyrinthProcessorBootstrap::bootstrap)
                .add(RoomType.REGISTRY_KEY, LabyrinthRoomBootstrap::bootstrap).add(LabyrinthEncounter.REGISTRY_KEY, LabyrinthEncounterBootstrap::bootstrap)
                .add(LabyrinthDefinition.REGISTRY_KEY, LabyrinthDefinitionBootstrap::bootstrap).add(ObeliskSite.REGISTRY_KEY, ObeliskSiteBootstrap::bootstrap)
                .add(InstabilityOutcome.REGISTRY_KEY, InstabilityOutcomeBootstrap::bootstrap).add(Registries.TRIM_MATERIAL, TTTrimBootstrap::materials)
                .add(Registries.TRIM_PATTERN, TTTrimBootstrap::patterns).add(Registries.VILLAGER_TRADE, TTVillagerTradeBootstrap::bootstrap);
    }

    @Override
    public void buildReloadableRegistry(RegistrySetBuilder registries) {
        registries.add(Registries.LOOT_TABLE,
                new LootTableProvider(Set.of(),
                        List.of(new LootTableProvider.SubProviderEntry(TTBlockLootSubProvider::new, LootContextParamSets.BLOCK),
                                new LootTableProvider.SubProviderEntry(TTEntityLootSubProvider::new, LootContextParamSets.ENTITY),
                                new LootTableProvider.SubProviderEntry(TTTaintedLootSubProvider::new, LootContextParamSets.ENTITY),
                                new LootTableProvider.SubProviderEntry(TTEntityRewardLootSubProvider::new, LootContextParamSets.ENTITY),
                                new LootTableProvider.SubProviderEntry(TTEquipmentLootSubProvider::new, LootContextParamSets.EQUIPMENT),
                                new LootTableProvider.SubProviderEntry(TTGameplayLootSubProvider::new, LootContextParamSets.CHEST))));
    }

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        if (System.getenv("THAUMATURGE_MIXIN_AUDIT") != null) {
            // Dev aid: force-load every mixin target so broken injections surface in one run.
            org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
        }
        FabricDataGenerator.Pack pack = generator.createPack();

        // Datapack registry entries (incl. loot tables); biome modifiers use NeoForge's format and location (data/<ns>/neoforge/biome_modifier/)
        pack.addProvider((output, lookup) -> new RegistryEntriesProvider(output, lookup, TTIds.MODID,
                List.of(RegistryEntriesProvider.registry(NeoForgeRegistries.Keys.BIOME_MODIFIERS, BiomeModifier.DIRECT_CODEC))));

        pack.addProvider((FabricPackOutput output) -> new TTEnglishProvider(output));
        pack.addProvider((FabricPackOutput output) -> new TTSoundDefinitionsProvider(output));
        pack.addProvider((FabricPackOutput output) -> new TTEquipmentAssetProvider(output));

        pack.addProvider((FabricPackOutput output) -> new TTModelProvider(output));
        pack.addProvider(TTRecipeProvider.Provider::new);
        pack.addProvider(AuraModifierProvider::new);
        pack.addProvider(EntityAspectsProvider::new);
        pack.addProvider(ChampionWhitelistProvider::new);
        pack.addProvider(SmelterStatsProvider::new);
        pack.addProvider(InfusionModifierProvider::new);
        pack.addProvider(TaintedProfileProvider::new);
        pack.addProvider(InfernalBonusProvider::new);
        pack.addProvider(GolemAccessoryItemProvider::new);
        pack.addProvider(StrippingProvider::new);
        pack.addProvider(FuelValuesProvider::new);
        pack.addProvider(FocusTierProvider::new);
        pack.addProvider(TrimMaterialBonusProvider::new);
        pack.addProvider(CrystalTrimMaterialProvider::new);
        pack.addProvider((FabricPackOutput output) -> new LabyrinthRoomProvider(output));
        pack.addProvider((FabricPackOutput output) -> new SparseTemplateProvider(output));

        TagsProvider<Block> blockTags = pack.addProvider(TTBlockTagsProvider::new);
        pack.addProvider((output, lookup) -> new TTItemTagsProvider(output, lookup, blockTags.contentsGetter()));
        pack.addProvider(TTDamageTypeTagsProvider::new);
        pack.addProvider(TTStructureTagsProvider::new);
        pack.addProvider(TTBiomeTagsProvider::new);
        pack.addProvider(TTMobEffectTagsProvider::new);
        pack.addProvider(TTFluidTagsProvider::new);
        pack.addProvider(TTEntityTypeTagsProvider::new);
        pack.addProvider(TTLabyrinthRoomTagsProvider::new);
        pack.addProvider(TTVillagerTradeTagsProvider::new);

        pack.addProvider(TTGlobalLootModifierProvider::new);
    }
}
