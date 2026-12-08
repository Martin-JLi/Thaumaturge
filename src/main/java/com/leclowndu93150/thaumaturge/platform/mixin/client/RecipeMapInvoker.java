package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.google.common.collect.Multimap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Builds a {@link RecipeMap} from Fabric's synchronized client recipes (26.3 only offers a HolderLookup factory). */
@Mixin(RecipeMap.class)
public interface RecipeMapInvoker {
    @Invoker("<init>")
    static RecipeMap thaumaturge$create(Multimap<RecipeType<?>, RecipeHolder<?>> byType, Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey) {
        throw new AssertionError();
    }
}
