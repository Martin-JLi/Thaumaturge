package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;gameEvent(Lnet/minecraft/core/Holder;)V", shift = At.Shift.AFTER), cancellable = true)
    private void thaumaturge$livingDeath(DamageSource source, CallbackInfo ci) {
        if (CommonHooks.onLivingDeath((ServerPlayer) (Object) this, source)) {
            ci.cancel();
        }
    }

    @Inject(method = "teleport", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;teleportSpectators(Lnet/minecraft/world/level/portal/TeleportTransition;Lnet/minecraft/server/level/ServerLevel;)V", shift = At.Shift.AFTER))
    private void thaumaturge$changedDimension(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> cir, @Local(name = "lastDimension") ResourceKey<Level> lastDimension) {
        EventHooks.firePlayerChangedDimensionEvent((ServerPlayer) (Object) this, lastDimension, transition.newLevel().dimension());
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void thaumaturge$clone(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        EventHooks.onPlayerClone((ServerPlayer) (Object) this, oldPlayer, !restoreAll);
    }
}
