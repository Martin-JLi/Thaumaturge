package com.leclowndu93150.thaumaturge.platform.neoforge.common.crafting;

import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** NeoForge custom ingredient, implemented on Fabric's custom ingredient API ({@link #toVanilla()} wraps it). */
public interface ICustomIngredient extends CustomIngredient {
    @Override
    boolean test(ItemStack stack);

    @Override
    Stream<Holder<Item>> items();

    /** Simple ingredients only depend on the item; Fabric calls this {@code !requiresTesting()}. */
    boolean isSimple();

    IngredientType<?> getType();

    @Override
    default boolean requiresTesting() {
        return !isSimple();
    }

    @Override
    default CustomIngredientSerializer<?> getSerializer() {
        return getType().serializer();
    }
}
