package com.leclowndu93150.thaumaturge.platform.mixin.events.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.LevelEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow
    public @Nullable ClientLevel level;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V"))
    private void thaumaturge$levelTickPre(CallbackInfo ci) {
        EventHooks.fireLevelTickPre(this.level, () -> true);
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V", shift = At.Shift.AFTER))
    private void thaumaturge$levelTickPost(CallbackInfo ci) {
        EventHooks.fireLevelTickPost(this.level, () -> true);
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void thaumaturge$unloadOnSetLevel(ClientLevel newLevel, CallbackInfo ci) {
        this.thaumaturge$unload();
    }

    @Inject(method = {"disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V",
            "clearClientLevel"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;level:Lnet/minecraft/client/multiplayer/ClientLevel;", opcode = Opcodes.PUTFIELD))
    private void thaumaturge$unloadOnDisconnect(CallbackInfo ci) {
        this.thaumaturge$unload();
    }

    @Unique
    private void thaumaturge$unload() {
        if (this.level != null) {
            NeoForge.EVENT_BUS.post(new LevelEvent.Unload(this.level));
        }
    }
}
