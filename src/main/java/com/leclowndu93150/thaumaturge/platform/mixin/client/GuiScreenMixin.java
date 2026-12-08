package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ScreenEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@link ScreenEvent.Opening} and {@link ScreenEvent.Closing} from {@code Gui#setScreen}.
 *
 * <p>Differs from NeoForge: for an explicitly passed screen the event fires at the head of {@code setScreen} (before the
 * old screen is removed), so cancellation keeps the old screen intact as in NeoForge. When {@code null} is passed and
 * vanilla substitutes a screen (title/death/chat), the event fires just before assignment and cannot be cancelled.
 */
@Mixin(Gui.class)
abstract class GuiScreenMixin {
    @Shadow
    public @Nullable Screen screen;

    @Unique
    private boolean thaumaturge$openingFired;

    @Unique
    private boolean thaumaturge$replacing;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$opening(@Nullable Screen newScreen, CallbackInfo ci) {
        this.thaumaturge$openingFired = false;
        if (newScreen == null) {
            this.thaumaturge$replacing = false;
            if (this.screen != null) {
                NeoForge.EVENT_BUS.post(new ScreenEvent.Closing(this.screen));
            }
            return;
        }
        if (this.thaumaturge$replacing) {
            // Re-entry with the screen chosen by an Opening listener: the event already fired once.
            this.thaumaturge$replacing = false;
        } else {
            ScreenEvent.Opening event = NeoForge.EVENT_BUS.post(new ScreenEvent.Opening(this.screen, newScreen));
            if (event.isCanceled()) {
                ci.cancel();
                return;
            }
            Screen replacement = event.getNewScreen();
            if (replacement != newScreen) {
                ci.cancel();
                this.thaumaturge$replacing = true;
                ((Gui) (Object) this).setScreen(replacement);
                return;
            }
        }
        this.thaumaturge$openingFired = true;
        if (this.screen != null && this.screen != newScreen) {
            NeoForge.EVENT_BUS.post(new ScreenEvent.Closing(this.screen));
        }
    }

    @ModifyVariable(method = "setScreen", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/Gui;screen:Lnet/minecraft/client/gui/screens/Screen;", opcode = Opcodes.PUTFIELD), argsOnly = true)
    private @Nullable Screen thaumaturge$substitutedOpening(@Nullable Screen resolved) {
        if (!this.thaumaturge$openingFired && resolved != null) {
            return NeoForge.EVENT_BUS.post(new ScreenEvent.Opening(null, resolved)).getNewScreen();
        }
        return resolved;
    }
}
