package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
    @Inject(method = "tickServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/ServerTickRateManager;tick()V"))
    private void thaumaturge$serverTickPre(BooleanSupplier haveTime, CallbackInfo ci) {
        EventHooks.fireServerTickPre(haveTime, (MinecraftServer) (Object) this);
    }

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void thaumaturge$serverTickPost(BooleanSupplier haveTime, CallbackInfo ci) {
        EventHooks.fireServerTickPost(haveTime, (MinecraftServer) (Object) this);
    }

    @Inject(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V"))
    private void thaumaturge$levelTickPre(BooleanSupplier haveTime, CallbackInfo ci, @Local ServerLevel level) {
        EventHooks.fireLevelTickPre(level, haveTime);
    }

    @Inject(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V", shift = At.Shift.AFTER))
    private void thaumaturge$levelTickPost(BooleanSupplier haveTime, CallbackInfo ci, @Local ServerLevel level) {
        EventHooks.fireLevelTickPost(level, haveTime);
    }
}
