package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.world.item.crafting.RecipeMap;

/** NeoForge patch method on {@link net.minecraft.world.item.crafting.RecipeManager}, implemented by {@code RecipeManagerMixin}. */
public interface IRecipeManagerExtension {
    default RecipeMap recipeMap() {
        throw new IllegalStateException("Implemented by RecipeManagerMixin");
    }
}
