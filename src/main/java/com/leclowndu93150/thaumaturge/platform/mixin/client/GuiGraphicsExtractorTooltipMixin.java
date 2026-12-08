package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.TooltipHooks;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Routes item tooltips through NeoForge's {@code RenderTooltipEvent.GatherComponents}, as NeoForge's patch does. */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorTooltipMixin {
    @Shadow
    public abstract int guiWidth();

    @Shadow
    public abstract int guiHeight();

    @Shadow
    private void setTooltipForNextFrameInternal(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner, @Nullable Identifier style, boolean replaceExisting, boolean extraSpaceAfterFirstLine) {}

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"))
    private void thaumaturge$captureStack(Font font, ItemStack itemStack, int xo, int yo, CallbackInfo ci) {
        TooltipHooks.tooltipStack = itemStack;
    }

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("RETURN"))
    private void thaumaturge$releaseStack(Font font, ItemStack itemStack, int xo, int yo, CallbackInfo ci) {
        TooltipHooks.tooltipStack = ItemStack.EMPTY;
    }

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$gatherComponents(Font font, List<Component> texts, Optional<TooltipComponent> optionalImage, int xo, int yo, @Nullable Identifier style, boolean extraSpaceAfterFirstLine, CallbackInfo ci) {
        List<ClientTooltipComponent> components = TooltipHooks.gatherTooltipComponents(TooltipHooks.tooltipStack, texts, optionalImage, xo, guiWidth(), guiHeight(), font);
        this.setTooltipForNextFrameInternal(font, components, xo, yo, DefaultTooltipPositioner.INSTANCE, style, false, extraSpaceAfterFirstLine);
        ci.cancel();
    }
}
