package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForgeMod;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge: stop creative flight once neither abilities nor the creative flight attribute allow it. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerFlightMixin {
    @Inject(method = "doTick", at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ServerPlayer;tickCount:I", ordinal = 0, shift = At.Shift.BEFORE), require = 0)
    private void thaumaturge$dropDisallowedFlight(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (self.getAbilities().flying && !NeoForgeMod.mayFly(self)) {
            self.getAbilities().flying = false;
            self.onUpdateAbilities();
        }
    }
}
