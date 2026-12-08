package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge routes bone meal through applyBonemeal (BonemealEvent); see {@link EventHooks#applyBonemeal}. */
@Mixin(BoneMealItem.class)
abstract class BoneMealItemMixin {
    @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BoneMealItem;growCrop(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean thaumaturge$applyBonemeal(ItemStack stack, Level level, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) UseOnContext context) {
        return EventHooks.applyBonemeal(stack, level, pos, context.getPlayer());
    }

    @Inject(method = "growCrop", at = @At("HEAD"), cancellable = true)
    private static void thaumaturge$growCrop(ItemStack stack, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(level instanceof ServerLevel && EventHooks.applyBonemeal(stack, level, pos, null));
    }
}
