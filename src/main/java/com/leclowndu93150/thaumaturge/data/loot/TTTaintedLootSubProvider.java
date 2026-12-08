package com.leclowndu93150.thaumaturge.data.loot;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;

public final class TTTaintedLootSubProvider implements LootTableSubProvider {
    private static final float LIVESTOCK_CHANCE = 1.0F / 3.0F;
    private static final float VILLAGER_CHANCE = 0.5F;
    private static final float VILLAGER_COIN_CHANCE = 1.0F / 13.0F;
    private static final int CHICKEN_TENDRIL_WEIGHT = 3;

    private final LootTableSubProvider.Context output;

    public TTTaintedLootSubProvider(LootTableSubProvider.Context output) {
        this.output = output;
    }

    @Override
    public void run() {
        output.accept(TTLootTables.TAINTED_COW, LootTable.lootTable().withPool(taintPool(1)));
        output.accept(TTLootTables.TAINTED_CREEPER, LootTable.lootTable().withPool(taintPool(1)));
        output.accept(TTLootTables.TAINTED_PIG, LootTable.lootTable().withPool(taintPool(1).when(LootItemRandomChanceCondition.randomChance(LIVESTOCK_CHANCE))));
        output.accept(TTLootTables.TAINTED_SHEEP, LootTable.lootTable().withPool(taintPool(1).when(LootItemRandomChanceCondition.randomChance(LIVESTOCK_CHANCE))));
        output.accept(TTLootTables.TAINTED_CHICKEN, LootTable.lootTable().withPool(taintPool(CHICKEN_TENDRIL_WEIGHT)));
        output.accept(TTLootTables.TAINTED_VILLAGER,
                LootTable.lootTable().withPool(taintPool(1).when(LootItemRandomChanceCondition.randomChance(VILLAGER_CHANCE)))
                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(Items.GOLD_NUGGET))
                                .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(output.lookup(Registries.ENCHANTMENT), VILLAGER_COIN_CHANCE, VILLAGER_COIN_CHANCE))));
    }

    private static LootPool.Builder taintPool(int tendrilWeight) {
        return LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(TTItems.TAINTED_GOO.get()))
                .add(LootItem.lootTableItem(TTItems.TAINT_TENDRIL.get()).setWeight(tendrilWeight));
    }
}
