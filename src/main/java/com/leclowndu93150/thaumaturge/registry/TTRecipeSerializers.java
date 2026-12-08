package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionEnchantmentRecipe;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRunicAugmentRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.SalisMundusRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerMultiblockRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerSimpleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerTagRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.label.LabelFilterRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapedCraftingRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapelessCraftingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredRegister;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.world.item.crafting.SmeltingRecipe;

public final class TTRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, TTIds.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DustTriggerSimpleRecipe>> DUST_TRIGGER_SIMPLE = RECIPE_SERIALIZERS.register("dust_trigger_simple",
            () -> DustTriggerSimpleRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DustTriggerTagRecipe>> DUST_TRIGGER_TAG = RECIPE_SERIALIZERS.register("dust_trigger_tag",
            () -> DustTriggerTagRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DustTriggerMultiblockRecipe>> DUST_TRIGGER_MULTIBLOCK = RECIPE_SERIALIZERS.register("dust_trigger_multiblock",
            () -> DustTriggerMultiblockRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<InfusionRecipe>> INFUSION = RECIPE_SERIALIZERS.register("infusion", () -> InfusionRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<InfusionEnchantmentRecipe>> INFUSION_ENCHANTMENT = RECIPE_SERIALIZERS.register("infusion_enchantment",
            () -> InfusionEnchantmentRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<InfusionRunicAugmentRecipe>> RUNIC_AUGMENT = RECIPE_SERIALIZERS.register("runic_augment",
            () -> InfusionRunicAugmentRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CrucibleRecipe>> CRUCIBLE = RECIPE_SERIALIZERS.register("crucible", () -> CrucibleRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ArcaneShapedCraftingRecipe>> ARCANE_SHAPED = RECIPE_SERIALIZERS.register("arcane_workbench_shaped",
            () -> ArcaneShapedCraftingRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ArcaneShapelessCraftingRecipe>> ARCANE_SHAPELESS = RECIPE_SERIALIZERS.register("arcane_workbench_shapeless",
            () -> ArcaneShapelessCraftingRecipe.SERIALIZER);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SalisMundusRecipe>> SALIS_MUNDUS = RECIPE_SERIALIZERS.register("salis_mundus",
            () -> new RecipeSerializer<>(SalisMundusRecipe.MAP_CODEC, SalisMundusRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LabelFilterRecipe>> LABEL_FILTER = RECIPE_SERIALIZERS.register("label_filter", () -> LabelFilterRecipe.SERIALIZER);

    private TTRecipeSerializers() {}

    public static void register(IEventBus modBus) {
        RECIPE_SERIALIZERS.register(modBus);
        // Fabric syncs recipes to clients per serializer (NeoForge did it per recipe type through
        // OnDatapackSyncEvent#sendRecipes): sync every Thaumaturge recipe plus vanilla smelting, as TTRecipeTypes asks.
        RECIPE_SERIALIZERS.getEntries().forEach(serializer -> {
            if (serializer.get().streamCodec() != null) {
                RecipeSynchronization.synchronizeRecipeSerializer(serializer.get());
            }
        });
        RecipeSynchronization.synchronizeRecipeSerializer(SmeltingRecipe.SERIALIZER);
    }
}
