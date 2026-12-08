package com.leclowndu93150.thaumaturge.platform.mixin.extensions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    /** Client counterpart of {@code ServerPlayerGameModeMixin#thaumaturge$onItemUseFirst}. */
    @Inject(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
    private void thaumaturge$onItemUseFirst(LocalPlayer player, InteractionHand hand, BlockHitResult blockHit, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = player.getItemInHand(hand).onItemUseFirst(new UseOnContext(player, hand, blockHit));
        if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
        }
    }

    @ModifyExpressionValue(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSecondaryUseActive()Z"))
    private boolean thaumaturge$sneakBypass(boolean secondaryUse, LocalPlayer player, InteractionHand hand, BlockHitResult blockHit) {
        return secondaryUse && !(player.getMainHandItem().doesSneakBypassUse(player.level(), blockHit.getBlockPos(), player)
                && player.getOffhandItem().doesSneakBypassUse(player.level(), blockHit.getBlockPos(), player));
    }
}
