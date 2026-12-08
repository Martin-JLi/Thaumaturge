package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientPlayerNetworkEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link ClientPlayerNetworkEvent.LoggingIn} and {@link ClientPlayerNetworkEvent.Clone} where NeoForge does. */
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Inject(method = "handleLogin", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setId(I)V", ordinal = 0))
    private void thaumaturge$fireLoggingIn(CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingIn(Minecraft.getInstance().gameMode, Minecraft.getInstance().player, Minecraft.getInstance().getConnection().getConnection()));
    }

    @Inject(method = "handleRespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addEntity(Lnet/minecraft/world/entity/Entity;)V"))
    private void thaumaturge$fireClone(CallbackInfo ci, @Local(ordinal = 0) LocalPlayer oldPlayer, @Local(ordinal = 1) LocalPlayer newPlayer) {
        NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.Clone(Minecraft.getInstance().gameMode, oldPlayer, newPlayer, newPlayer.connection.getConnection()));
    }
}
