package com.leclowndu93150.thaumaturge.client.recipes;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.Thaumaturge;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RecipesReceivedEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class TTClientRecipes {

    private static RecipeMap recipeMap = RecipeMap.EMPTY;
    private static final Set<RecipeType<?>> knownRecipeTypes = Collections.newSetFromMap(new IdentityHashMap<>());

    private TTClientRecipes() {}

    public static void clear() {
        recipeMap = RecipeMap.EMPTY;
        knownRecipeTypes.clear();
    }

    @SubscribeEvent
    public static void receiveRecipes(RecipesReceivedEvent event) {
        recipeMap = event.getRecipeMap();
        knownRecipeTypes.clear();
        knownRecipeTypes.addAll(event.getRecipeTypes());
    }

    public static RecipeMap getRecipeMapForType(Level level, RecipeType<?> recipeType) {
        if (level instanceof ClientLevel) {
            if (!knownRecipeTypes.contains(recipeType)) {
                Thaumaturge.LOGGER.warn("Recipes of type {} haven't been received yet.", recipeType);
                return RecipeMap.EMPTY;
            }

            return recipeMap;
        }

        return RecipeMap.EMPTY;
    }
}
