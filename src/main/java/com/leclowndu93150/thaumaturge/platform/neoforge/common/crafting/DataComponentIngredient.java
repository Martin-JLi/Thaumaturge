package com.leclowndu93150.thaumaturge.platform.neoforge.common.crafting;

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/**
 * NeoForge's (non-strict) data component ingredient, mapped to Fabric's {@code fabric:components} ingredient, which
 * likewise matches stacks that contain the given components.
 */
public final class DataComponentIngredient {
    private DataComponentIngredient() {}

    public static <T> Ingredient of(DataComponentType<? super T> type, T value, ItemLike... items) {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        set(builder, type, value);
        return of(builder.build(), items);
    }

    @SuppressWarnings("unchecked")
    private static <T> void set(DataComponentPatch.Builder builder, DataComponentType<? super T> type, T value) {
        builder.set((DataComponentType<T>) type, value);
    }

    public static Ingredient of(DataComponentPatch components, ItemLike... items) {
        return DefaultCustomIngredients.components(Ingredient.of(items), components);
    }
}
