package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.api.spell.affinity.AspectAffinity;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthEncounter;
import com.leclowndu93150.thaumaturge.api.recipe.Blueprint;
import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanEntry;
import com.leclowndu93150.thaumaturge.content.aspect.Aspect;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.LabyrinthDefinition;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.RoomType;
import com.leclowndu93150.thaumaturge.content.eldritch.site.ObeliskSite;
import com.leclowndu93150.thaumaturge.content.infusion.instability.InstabilityOutcome;
import com.leclowndu93150.thaumaturge.content.pech.PechTradeTable;
import com.leclowndu93150.thaumaturge.content.research.ResearchCategory;
import com.leclowndu93150.thaumaturge.content.research.ResearchEntry;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

public final class TTDatapackRegistries {
    private TTDatapackRegistries() {}

    /** Datapack registries; those given a network codec are synced to clients. */
    public static void register() {
        DynamicRegistries.registerSynced(IAspect.REGISTRY_KEY, Aspect.CODEC, Aspect.CODEC);
        DynamicRegistries.registerSynced(Blueprint.REGISTRY_KEY, Blueprint.CODEC, Blueprint.CODEC);
        DynamicRegistries.registerSynced(IResearchCategory.REGISTRY_KEY, ResearchCategory.CODEC, ResearchCategory.CODEC);
        DynamicRegistries.registerSynced(IResearchEntry.REGISTRY_KEY, ResearchEntry.CODEC, ResearchEntry.CODEC);
        DynamicRegistries.registerSynced(ScanEntry.REGISTRY_KEY, ScanEntry.CODEC, ScanEntry.CODEC);
        DynamicRegistries.register(PechTradeTable.REGISTRY_KEY, PechTradeTable.CODEC);
        DynamicRegistries.registerSynced(SpellPart.REGISTRY_KEY, SpellPart.CODEC, SpellPart.CODEC);
        DynamicRegistries.registerSynced(AspectAffinity.REGISTRY_KEY, AspectAffinity.CODEC, AspectAffinity.CODEC);
        DynamicRegistries.register(LabyrinthEncounter.REGISTRY_KEY, LabyrinthEncounter.DIRECT_CODEC);
        DynamicRegistries.register(RoomType.REGISTRY_KEY, RoomType.CODEC);
        DynamicRegistries.register(LabyrinthDefinition.REGISTRY_KEY, LabyrinthDefinition.CODEC);
        DynamicRegistries.register(ObeliskSite.REGISTRY_KEY, ObeliskSite.CODEC);
        DynamicRegistries.register(InstabilityOutcome.REGISTRY_KEY, InstabilityOutcome.CODEC);
    }
}
