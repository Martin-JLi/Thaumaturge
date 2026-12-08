package com.leclowndu93150.thaumaturge.platform.mixin.datagen;

import java.util.Map;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets block loot providers validate only their own blocks (NeoForge's {@code getKnownBlocks} behaviour). */
@Mixin(BlockLootSubProvider.class)
public interface BlockLootSubProviderAccessor {
    @Accessor("map")
    Map<ResourceKey<LootTable>, LootTable.Builder> thaumaturge$getMap();
}
