package com.leclowndu93150.thaumaturge.platform.mixin.datagen;

import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes the private stack-result constructor (NeoForge makes it public) so cooking recipes can yield more than one item. */
@Mixin(SimpleCookingRecipeBuilder.class)
public interface SimpleCookingRecipeBuilderInvoker {
    @Invoker("<init>")
    static SimpleCookingRecipeBuilder thaumaturge$create(RecipeCategory craftingCategory, CookingBookCategory cookingCategory, ItemStackTemplate result, Ingredient ingredient, float experience, int cookingTime, AbstractCookingRecipe.Factory<?> factory) {
        throw new AssertionError();
    }
}
