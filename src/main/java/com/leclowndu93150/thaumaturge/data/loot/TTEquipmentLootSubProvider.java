package com.leclowndu93150.thaumaturge.data.loot;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import com.leclowndu93150.thaumaturge.content.entity.loot.DifficultyValue;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public final class TTEquipmentLootSubProvider implements LootTableSubProvider {
    private static final float CLERIC_BOOTS_CHANCE = 0.1F;
    private static final float CLERIC_BOOTS_CHANCE_HARD = 0.3F;
    private static final float KNIGHT_SPECIAL_CHANCE = 0.01F;
    private static final float KNIGHT_SPECIAL_CHANCE_HARD = 0.05F;
    private static final int KNIGHT_VOID_WEIGHT = 1;
    private static final int KNIGHT_THAUMIUM_BARE_WEIGHT = 2;
    private static final int KNIGHT_THAUMIUM_HELMED_WEIGHT = 2;
    private static final float ZOMBIE_GEAR_CHANCE = 0.6F;
    private static final float ZOMBIE_GEAR_CHANCE_HARD = 0.9F;

    private final LootTableSubProvider.Context output;

    public TTEquipmentLootSubProvider(LootTableSubProvider.Context output) {
        this.output = output;
    }

    @Override
    public void run() {
        output.accept(TTLootTables.EQUIPMENT_CULTIST_CLERIC, withEach(LootTable.lootTable(), TTItems.CRIMSON_ROBE_HELM.get(), TTItems.CRIMSON_ROBE_CHEST.get(), TTItems.CRIMSON_ROBE_LEGS.get())
                .withPool(chance(TTItems.CRIMSON_BOOTS.get(), hardOr(CLERIC_BOOTS_CHANCE_HARD, CLERIC_BOOTS_CHANCE))));
        output.accept(TTLootTables.EQUIPMENT_CULTIST_KNIGHT,
                withEach(LootTable.lootTable().withPool(knightArms()), TTItems.CRIMSON_PLATE_CHEST.get(), TTItems.CRIMSON_PLATE_LEGS.get(), TTItems.CRIMSON_BOOTS.get()));
        output.accept(TTLootTables.EQUIPMENT_CULTIST_LEADER,
                withEach(LootTable.lootTable(), TTItems.CRIMSON_PRAETOR_HELM.get(), TTItems.CRIMSON_PRAETOR_CHEST.get(), TTItems.CRIMSON_PRAETOR_LEGS.get(), TTItems.CRIMSON_BOOTS.get())
                        .withPool(single(AlternativesEntry.alternatives(LootItem.lootTableItem(TTItems.VOID_SWORD.get()).when(LootItemRandomChanceCondition.randomChance(onlyOn(Difficulty.EASY))),
                                LootItem.lootTableItem(TTItems.CRIMSON_BLADE.get())))));
        output.accept(TTLootTables.EQUIPMENT_CULTIST_RANGER,
                withEach(LootTable.lootTable(), TTItems.CRIMSON_RANGER_HELM.get(), TTItems.CRIMSON_RANGER_CHEST.get(), TTItems.CRIMSON_RANGER_LEGS.get(), TTItems.THAUMIUM_AXE.get())
                        .withPool(chance(TTItems.CRIMSON_BOOTS.get(), hardOr(CLERIC_BOOTS_CHANCE_HARD, CLERIC_BOOTS_CHANCE))));
        output.accept(TTLootTables.EQUIPMENT_CULTIST_RANGER_CAPTAIN, withEach(LootTable.lootTable(), TTItems.CRIMSON_CAPTAIN_HELM.get(), TTItems.CRIMSON_CAPTAIN_CHEST.get(),
                TTItems.CRIMSON_RANGER_LEGS.get(), TTItems.CRIMSON_BOOTS.get(), TTItems.THAUMIUM_AXE.get()));
        Holder<ContextFloatProvider> zombieGear = hardOr(ZOMBIE_GEAR_CHANCE_HARD, ZOMBIE_GEAR_CHANCE);
        output.accept(TTLootTables.EQUIPMENT_INHABITED_ZOMBIE, withEach(LootTable.lootTable(), TTItems.CRIMSON_PLATE_HELM.get()).withPool(chance(TTItems.CRIMSON_PLATE_CHEST.get(), zombieGear))
                .withPool(chance(TTItems.CRIMSON_PLATE_LEGS.get(), zombieGear)));
    }

    private static LootPool.Builder knightArms() {
        LootTable special = LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                        .add(NestedLootTable.inlineLootTable(kit(TTItems.VOID_SWORD.get(), TTItems.CRIMSON_ROBE_HELM.get())).setWeight(KNIGHT_VOID_WEIGHT))
                        .add(LootItem.lootTableItem(TTItems.THAUMIUM_SWORD.get()).setWeight(KNIGHT_THAUMIUM_BARE_WEIGHT))
                        .add(NestedLootTable.inlineLootTable(kit(TTItems.THAUMIUM_SWORD.get(), TTItems.CRIMSON_PLATE_HELM.get())).setWeight(KNIGHT_THAUMIUM_HELMED_WEIGHT)))
                .build();
        return single(
                AlternativesEntry.alternatives(NestedLootTable.inlineLootTable(special).when(LootItemRandomChanceCondition.randomChance(hardOr(KNIGHT_SPECIAL_CHANCE_HARD, KNIGHT_SPECIAL_CHANCE))),
                        NestedLootTable.inlineLootTable(kit(Items.IRON_SWORD, TTItems.CRIMSON_PLATE_HELM.get()))));
    }

    private static LootTable kit(ItemLike... items) {
        return withEach(LootTable.lootTable(), items).build();
    }

    private static LootTable.Builder withEach(LootTable.Builder table, ItemLike... items) {
        for (ItemLike item : items) {
            table.withPool(single(LootItem.lootTableItem(item)));
        }
        return table;
    }

    private static LootPool.Builder chance(ItemLike item, Holder<ContextFloatProvider> chance) {
        return single(LootItem.lootTableItem(item)).when(LootItemRandomChanceCondition.randomChance(chance));
    }

    private static LootPool.Builder single(LootPoolEntryContainer.Builder<?> entry) {
        return LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(entry);
    }

    private static Holder<ContextFloatProvider> hardOr(float hard, float otherwise) {
        return Holder.direct(DifficultyValue.of(Map.of(Difficulty.HARD, hard), otherwise));
    }

    private static Holder<ContextFloatProvider> onlyOn(Difficulty difficulty) {
        return Holder.direct(DifficultyValue.of(Map.of(difficulty, 1.0F), 0.0F));
    }
}
