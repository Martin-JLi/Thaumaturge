package com.leclowndu93150.thaumaturge.data.loot;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import com.leclowndu93150.thaumaturge.data.lang.LoreBookTextEn;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.ListOperation;
import net.minecraft.world.level.storage.loot.functions.SetBookCoverFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetWrittenBookPagesFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public final class TTGameplayLootSubProvider implements LootTableSubProvider {
    private static final int BAG_MIN_ROLLS = 8;
    private static final int BAG_MAX_ROLLS = 12;

    private static final int COMMON_EMPTY_WEIGHT = 6;
    private static final int UNCOMMON_EMPTY_WEIGHT = 12;
    private static final int RARE_EMPTY_WEIGHT = 40;
    private static final int LIBRARY_EMPTY_WEIGHT = 1;
    private static final int SMITH_EMPTY_WEIGHT = 1;

    private static final float LORE_CHANCE = 0.0005F;
    private static final float ARCANE_TEMPLATE_TREASURE_CHANCE = 0.1F;
    private static final float ARCANE_TEMPLATE_COMMON_BAG_CHANCE = 0.05F;
    private static final float OCCULT_TEMPLATE_UNCOMMON_BAG_CHANCE = 0.05F;
    private static final float OCCULT_TEMPLATE_RARE_BAG_CHANCE = 0.1F;
    private static final int KEY_ROOM_POOL_MIN = 2;
    private static final int KEY_ROOM_POOL_MAX = 4;
    private static final int KEY_ROOM_CHEST_ROLLS = 2;
    private static final int BOSS_BAGS_MIN = 1;
    private static final int BOSS_BAGS_MAX = 2;
    private static final int BOSS_POOL_MIN = 4;
    private static final int BOSS_POOL_MAX = 6;
    private static final int BOSS_CHEST_ROLLS = 4;
    private static final String LORE_TITLE = "A Message to the World";
    private static final String LORE_AUTHOR = "A Thaumaturge";

    private final LootTableSubProvider.Context output;

    public TTGameplayLootSubProvider(LootTableSubProvider.Context output) {
        this.output = output;
    }

    @Override
    public void run() {
        output.accept(TTLootTables.LOOT_BAG_COMMON, bagTable(TreasureLootPools.COMMON).withPool(templatePool(TTItems.ARCANE_ARMOR_TRIM_SMITHING_TEMPLATE, ARCANE_TEMPLATE_COMMON_BAG_CHANCE)));
        output.accept(TTLootTables.LOOT_BAG_UNCOMMON, bagTable(TreasureLootPools.UNCOMMON).withPool(templatePool(TTItems.OCCULT_ARMOR_TRIM_SMITHING_TEMPLATE, OCCULT_TEMPLATE_UNCOMMON_BAG_CHANCE)));
        output.accept(TTLootTables.LOOT_BAG_RARE,
                bagTable(TreasureLootPools.RARE).withPool(lorePool()).withPool(templatePool(TTItems.OCCULT_ARMOR_TRIM_SMITHING_TEMPLATE, OCCULT_TEMPLATE_RARE_BAG_CHANCE)));

        output.accept(TTLootTables.TREASURE_COMMON,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(EmptyLootItem.emptyItem().setWeight(COMMON_EMPTY_WEIGHT)).add(entry(TTItems.LOOT_BAG_COMMON, 2))
                                .add(entry(TTItems.QUICKSILVER, 2, 1, 3)).add(entry(TTItems.AMBER, 2, 1, 3)).add(entry(TTItems.NUGGET_QUICKSILVER, 2, 2, 6)).add(entry(TTItems.SALIS_MUNDUS, 1, 1, 2)))
                        .withPool(templatePool(TTItems.ARCANE_ARMOR_TRIM_SMITHING_TEMPLATE, ARCANE_TEMPLATE_TREASURE_CHANCE)));

        output.accept(TTLootTables.TREASURE_UNCOMMON,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(EmptyLootItem.emptyItem().setWeight(UNCOMMON_EMPTY_WEIGHT)).add(entry(TTItems.LOOT_BAG_UNCOMMON, 2))
                                .add(entry(TTItems.AMULET_MUNDANE, 1)).add(entry(TTItems.RING_MUNDANE, 1)).add(entry(TTItems.GIRDLE_MUNDANE, 1)).add(entry(TTItems.CURIO_ARCANE, 2))
                                .add(entry(TTItems.CURIO_PRESERVED, 1))));

        output.accept(TTLootTables.TREASURE_RARE,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(EmptyLootItem.emptyItem().setWeight(RARE_EMPTY_WEIGHT)).add(entry(TTItems.LOOT_BAG_RARE, 3))
                                .add(entry(TTItems.THAUMONOMICON, 1)).add(entry(TTItems.THAUMIUM_SWORD, 1)).add(entry(TTItems.THAUMIUM_PICKAXE, 1)).add(entry(TTItems.THAUMIUM_AXE, 1))
                                .add(entry(TTItems.THAUMIUM_HOE, 1)).add(entry(TTItems.AMULET_FANCY, 1)).add(entry(TTItems.RING_FANCY, 1)).add(entry(TTItems.GIRDLE_FANCY, 1))
                                .add(entry(TTItems.RING_APPRENTICE, 1)).add(entry(TTItems.AMULET_VIS, 1)).add(entry(TTItems.CURIO_ANCIENT, 2)))
                        .withPool(lorePool()));

        output.accept(TTLootTables.TREASURE_LIBRARY,
                LootTable.lootTable().withPool(
                        LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(EmptyLootItem.emptyItem().setWeight(LIBRARY_EMPTY_WEIGHT)).add(entry(TTItems.CURIO_KNOWLEDGE, 3, 1, 2)))
                        .withPool(lorePool()));

        output.accept(TTLootTables.TREASURE_SMITH, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(EmptyLootItem.emptyItem().setWeight(SMITH_EMPTY_WEIGHT)).add(entry(TTItems.QUICKSILVER, 2, 1, 3))));

        output.accept(TTLootTables.LABYRINTH_KEY_ROOM, labyrinthReward(TTItems.LOOT_BAG_UNCOMMON, ContextIntProviders.exactly(1), TreasureLootPools.UNCOMMON,
                ContextIntProviders.between(KEY_ROOM_POOL_MIN, KEY_ROOM_POOL_MAX), KEY_ROOM_CHEST_ROLLS, TTLootTables.TREASURE_UNCOMMON));
        for (ResourceKey<LootTable> boss : List.of(TTLootTables.LABYRINTH_WARDEN, TTLootTables.LABYRINTH_GOLEM, TTLootTables.LABYRINTH_CRIMSON_PORTAL, TTLootTables.LABYRINTH_TAINT_SWARM,
                TTLootTables.LABYRINTH_HIEROPHANT)) {
            output.accept(boss, labyrinthReward(TTItems.LOOT_BAG_RARE, ContextIntProviders.between(BOSS_BAGS_MIN, BOSS_BAGS_MAX), TreasureLootPools.RARE,
                    ContextIntProviders.between(BOSS_POOL_MIN, BOSS_POOL_MAX), BOSS_CHEST_ROLLS, TTLootTables.TREASURE_RARE));
        }
        output.accept(TTLootTables.LABYRINTH_PRIMORDIAL_PEARL,
                LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(TTItems.PRIMORDIAL_PEARL.get()))));

        output.accept(TTLootTables.LORE_BOOK,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                                .add(LootItem.lootTableItem(Items.WRITTEN_BOOK).apply(() -> new SetWrittenBookPagesFunction(Optional.empty(), messagePages(), ListOperation.ReplaceAll.INSTANCE))
                                        .apply(() -> new SetBookCoverFunction(Optional.empty(), Optional.of(Filterable.passThrough(LORE_TITLE)), Optional.of(LORE_AUTHOR), Optional.empty())))));
    }

    private LootTable.Builder labyrinthReward(ItemLike bag, Holder<ContextIntProvider> bags, int rarity, Holder<ContextIntProvider> treasureRolls, int chestRolls, ResourceKey<LootTable> chest) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(bag).apply(SetItemCountFunction.setCount(bags))))
                .withPool(TreasureLootPools.treasurePool(output.lookup(Registries.ENCHANTMENT), rarity, treasureRolls))
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(chestRolls)).add(NestedLootTable.lootTableReference(output.lookup(Registries.LOOT_TABLE).getOrThrow(chest))));
    }

    private static LootPool.Builder templatePool(ItemLike template, float chance) {
        return LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).when(LootItemRandomChanceCondition.randomChance(chance)).add(LootItem.lootTableItem(template));
    }

    private LootPool.Builder lorePool() {
        return LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).when(LootItemRandomChanceCondition.randomChance(LORE_CHANCE))
                .add(NestedLootTable.lootTableReference(output.lookup(Registries.LOOT_TABLE).getOrThrow(TTLootTables.LORE_BOOK)));
    }

    private static List<Filterable<Component>> messagePages() {
        List<Filterable<Component>> pages = new ArrayList<>(LoreBookTextEn.pageCount());
        for (int page = 1; page <= LoreBookTextEn.pageCount(); page++) {
            pages.add(Filterable.passThrough(Component.translatable(LoreBookTextEn.pageKey(page))));
        }
        return pages;
    }

    private static SingleEntryContainerBase.Builder<?> entry(ItemLike item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    private static SingleEntryContainerBase.Builder<?> entry(ItemLike item, int weight, int min, int max) {
        return LootItem.lootTableItem(item).setWeight(weight).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)));
    }

    private LootTable.Builder bagTable(int rarity) {
        return LootTable.lootTable().withPool(TreasureLootPools.treasurePool(output.lookup(Registries.ENCHANTMENT), rarity, ContextIntProviders.between(BAG_MIN_ROLLS, BAG_MAX_ROLLS)));
    }
}
