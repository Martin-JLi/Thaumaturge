package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientPlayerNetworkEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.objectweb.asm.Opcodes;

/** Fires {@link ClientPlayerNetworkEvent.LoggingOut} in {@code Minecraft#disconnect}, before the game mode is cleared. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow
    public @Nullable MultiPlayerGameMode gameMode;

    @Shadow
    public @Nullable LocalPlayer player;

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;gameMode:Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;", opcode = Opcodes.PUTFIELD))
    private void thaumaturge$fireLoggingOut(CallbackInfo ci) {
        LocalPlayer p = this.player;
        NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(this.gameMode, p, p != null && p.connection != null ? p.connection.getConnection() : null));
    }
}
