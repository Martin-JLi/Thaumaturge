package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.builtin;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.DataMapType;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * The NeoForge 26.1 built-in data maps Thaumaturge uses (removed in NeoForge 26.3 in favour of vanilla's cooking fuel
 * component and block transformers). Applied on Fabric by {@code FuelAndStrippingBridge}.
 */
public final class NeoForgeDataMaps {
    /** Items burnable in furnaces; bridged to the {@code minecraft:cooking_fuel} default component. */
    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType.builder(id("furnace_fuels"), Registries.ITEM, FurnaceFuel.CODEC).synced(FurnaceFuel.BURN_TIME_CODEC, false).build();

    /** Logs stripped by axes; consulted before the vanilla {@code minecraft:axe} block transformer. */
    public static final DataMapType<Block, Strippable> STRIPPABLES = DataMapType.builder(id("strippables"), Registries.BLOCK, Strippable.CODEC).synced(Strippable.STRIPPED_BLOCK_CODEC, false).build();

    private NeoForgeDataMaps() {}

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(FURNACE_FUELS);
        event.register(STRIPPABLES);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("neoforge", path);
    }
}
