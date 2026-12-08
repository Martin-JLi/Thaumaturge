package com.leclowndu93150.thaumaturge.data.loot;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;

public final class TTEntityRewardLootSubProvider implements LootTableSubProvider {
    private static final float CHAMPION_RARE_PER_LEVEL = 1.0F / 9.0F;
    private static final float CHAMPION_UNCOMMON_CHANCE = 4.0F / 9.0F;
    private static final List<Float> CHAMPION_UNCOMMON_BY_LEVEL = List.of(5.0F / 9.0F, 5.0F / 8.0F, 5.0F / 7.0F, 5.0F / 6.0F);

    private final LootTableSubProvider.Context output;

    public TTEntityRewardLootSubProvider(LootTableSubProvider.Context output) {
        this.output = output;
    }

    @Override
    public void run() {
        output.accept(TTLootTables.CHAMPION_BAG, championBag());
    }

    private LootTable.Builder championBag() {
        Holder<Enchantment> looting = output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        LootItemCondition.Builder rare = () -> new LootItemRandomChanceWithEnchantedBonusCondition(0.0F, LevelBasedValue.perLevel(0.0F, CHAMPION_RARE_PER_LEVEL), looting);
        LootItemCondition.Builder uncommon = () -> new LootItemRandomChanceWithEnchantedBonusCondition(CHAMPION_UNCOMMON_CHANCE,
                LevelBasedValue.lookup(CHAMPION_UNCOMMON_BY_LEVEL, LevelBasedValue.constant(1.0F)), looting);
        return LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(AlternativesEntry.alternatives(LootItem.lootTableItem(TTItems.LOOT_BAG_RARE.get()).when(rare),
                        LootItem.lootTableItem(TTItems.LOOT_BAG_UNCOMMON.get()).when(uncommon), LootItem.lootTableItem(TTItems.LOOT_BAG_COMMON.get()))));
    }
}
