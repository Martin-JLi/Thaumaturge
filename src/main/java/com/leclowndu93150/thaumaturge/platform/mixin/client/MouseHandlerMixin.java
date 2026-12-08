package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.InputEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires the cancellable {@link InputEvent.MouseButton.Pre} in {@code MouseHandler#onButton}, as NeoForge does. */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;overlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0), cancellable = true)
    private void thaumaturge$mouseButtonPre(long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo ci) {
        if (NeoForge.EVENT_BUS.post(new InputEvent.MouseButton.Pre(rawButtonInfo, action)).isCanceled()) {
            ci.cancel();
        }
    }
}
