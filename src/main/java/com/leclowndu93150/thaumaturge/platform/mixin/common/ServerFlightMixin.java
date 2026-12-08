package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForgeMod;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerFlightMixin {
    @Shadow
    public ServerPlayer player;

    @ModifyExpressionValue(method = {"handleMovePlayer", "handlePlayerAbilities"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Abilities;mayfly:Z"))
    private boolean thaumaturge$creativeFlight(boolean mayfly) {
        return mayfly || NeoForgeMod.mayFly(player);
    }
}
