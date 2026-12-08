package com.leclowndu93150.thaumaturge.platform.datagen;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.ICondition;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.Nullable;

/**
 * Replacement for NeoForge's {@code RecipeOutput#withConditions}. Must be used inside a
 * {@link net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider}, which writes the attached conditions as
 * {@code fabric:load_conditions} (same mechanism as {@code FabricRecipeProvider#withConditions}).
 */
public final class ConditionalRecipeOutput {
    private ConditionalRecipeOutput() {}

    public static RecipeOutput withConditions(RecipeOutput output, ICondition... conditions) {
        List<ResourceCondition> converted = FabricConditions.toFabricList(List.of(conditions));
        ResourceCondition[] fabricConditions = converted.toArray(ResourceCondition[]::new);
        return new RecipeOutput() {
            @Override
            public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
                FabricDataGenHelper.addConditions(recipe, fabricConditions);
                if (advancement != null) {
                    FabricDataGenHelper.addConditions(advancement.value(), fabricConditions);
                }
                output.accept(key, recipe, advancement);
            }

            @Override
            public Advancement.Builder advancement() {
                return output.advancement();
            }

            @Override
            public Identifier getRecipeIdentifier(Identifier recipeId) {
                return output.getRecipeIdentifier(recipeId);
            }

            @Override
            public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
                return output.lookup(key);
            }

            @Override
            public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
                return output.listContextElements(key);
            }
        };
    }
}
