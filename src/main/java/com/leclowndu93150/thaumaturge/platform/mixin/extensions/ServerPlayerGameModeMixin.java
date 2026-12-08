package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    /**
     * NeoForge: {@code ItemStack#onItemUseFirst} runs before the block is used (non-spectator branch). NeoForge skips it
     * when {@code RightClickBlock#getUseItem()} is FALSE; that event result lives in the events layer and is not consulted.
     */
    @Inject(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
    private void thaumaturge$onItemUseFirst(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = itemStack.onItemUseFirst(new UseOnContext(player, hand, hitResult));
        if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
        }
    }

    /** NeoForge: sneaking does not suppress block use when both held items allow it. */
    @ModifyExpressionValue(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSecondaryUseActive()Z"))
    private boolean thaumaturge$sneakBypass(boolean secondaryUse, ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult) {
        return secondaryUse
                && !(player.getMainHandItem().doesSneakBypassUse(level, hitResult.getBlockPos(), player) && player.getOffhandItem().doesSneakBypassUse(level, hitResult.getBlockPos(), player));
    }
}
