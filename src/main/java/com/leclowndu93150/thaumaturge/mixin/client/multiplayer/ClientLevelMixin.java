package com.leclowndu93150.thaumaturge.mixin.client.multiplayer;

import com.leclowndu93150.thaumaturge.client.warding.WardClientHandler;
import com.leclowndu93150.thaumaturge.content.warding.ClientWardHolder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    // 26.3 merged NeoForge's hit-result aware addBreakingBlockEffect into addBreakingBlockEffects; the hit is the client's
    // current crosshair target.
    @Inject(method = "addBreakingBlockEffects(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)V", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$wardHitEffect(BlockPos pos, Direction direction, boolean playSound, CallbackInfo ci) {
        if (ClientWardHolder.isWarded(pos)) {
            HitResult hitResult = net.minecraft.client.Minecraft.getInstance().hitResult;
            WardClientHandler.spawnHitEffect((ClientLevel) (Object) this, pos, direction, hitResult);
            ci.cancel();
        }
    }
}
