package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.builtin.FurnaceFuel;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.builtin.Strippable;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import org.jspecify.annotations.Nullable;

/**
 * Applies NeoForge 26.1's built-in data maps on 26.3: {@code neoforge:furnace_fuels} entries become the
 * {@code minecraft:cooking_fuel} default component of the item (unless it already has one), and
 * {@code neoforge:strippables} entries are tried before the vanilla {@code minecraft:axe} block transformer.
 */
public final class FuelAndStrippingBridge {
    private FuelAndStrippingBridge() {}

    /** Called after data maps were applied (server reload) or received (client sync). */
    public static void afterDataMapsApplied() {
        for (Map.Entry<ResourceKey<Item>, FurnaceFuel> entry : DataMapStore.getMap(NeoForgeDataMaps.FURNACE_FUELS).entrySet()) {
            BuiltInRegistries.ITEM.get(entry.getKey()).ifPresent(holder -> bindFuel(holder, entry.getValue()));
        }
    }

    private static void bindFuel(Holder.Reference<Item> holder, FurnaceFuel fuel) {
        if (!holder.areComponentsBound() || holder.components().has(DataComponents.COOKING_FUEL)) {
            return;
        }
        CookingFuel cookingFuel = new CookingFuel(new ResolvableInt.Constant(fuel.burnTime()), new ResolvableFloat.Reference(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER));
        holder.bindComponents(DataComponentMap.builder().addAll(holder.components()).set(DataComponents.COOKING_FUEL, cookingFuel).build());
    }

    /** Returns the stripping result if the clicked block has a {@code neoforge:strippables} entry and {@code transformer} is the axe. */
    public static @Nullable InteractionResult tryStrip(BlockTransformer transformer, UseOnContext context) {
        Level level = context.getLevel();
        BlockTransformer axe = level.registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER).getValue(BlockTransformers.AXE);
        if (axe != transformer) {
            return null;
        }
        Strippable strippable = level.getBlockState(context.getClickedPos()).getBlock().builtInRegistryHolder().getData(NeoForgeDataMaps.STRIPPABLES);
        if (strippable == null) {
            return null;
        }
        BlockTransformer.BlockTransformData data = BlockTransformer.BlockTransformData.builder(new CopyPropertiesProvider(strippable.strippedBlock())).sound(SoundEvents.AXE_STRIP).build();
        InteractionResult result = new BlockTransformer(List.of(data)).transformBlock(context);
        return result == InteractionResult.PASS ? null : result;
    }
}
