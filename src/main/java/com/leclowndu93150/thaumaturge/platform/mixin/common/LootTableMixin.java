package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.loot.LootModifierManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge routes every non-raw {@code getRandomItems} through {@code getRandomItems(LootContext)} and applies global
 * loot modifiers to its (stack-split) result. Same here: the params-based consumer variants are redirected to the
 * context-based one, which collects, modifies and forwards the drops.
 */
@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @Shadow
    @Final
    private Optional<Identifier> randomSequence;

    @Shadow
    public abstract void getRandomItems(LootContext context, Consumer<ItemStack> output);

    @WrapMethod(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V")
    private void thaumaturge$applyGlobalLootModifiers(LootContext context, Consumer<ItemStack> output, Operation<Void> original) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        original.call(context, (Consumer<ItemStack>) loot::add);
        LootModifierManager.modifyLoot((LootTable) (Object) this, loot, context).forEach(output);
    }

    @Inject(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$routeSeeded(LootParams params, long seed, Consumer<ItemStack> output, CallbackInfo ci) {
        getRandomItems(new LootContext.Builder(params).withOptionalRandomSeed(seed).create(randomSequence), output);
        ci.cancel();
    }

    @Inject(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$routeParams(LootParams params, Consumer<ItemStack> output, CallbackInfo ci) {
        getRandomItems(new LootContext.Builder(params).create(randomSequence), output);
        ci.cancel();
    }
}
