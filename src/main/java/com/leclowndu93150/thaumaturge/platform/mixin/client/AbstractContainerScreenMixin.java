package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.TooltipHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Supplies the hovered stack as tooltip context, as NeoForge's AbstractContainerScreen patch does. */
@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin {
    @WrapOperation(method = "extractTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V"))
    private void thaumaturge$withStack(GuiGraphicsExtractor graphics, Font font, List<Component> texts, Optional<TooltipComponent> image, int x, int y, Identifier style, boolean extraSpace, Operation<Void> original, @Local ItemStack item) {
        TooltipHooks.tooltipStack = item;
        try {
            original.call(graphics, font, texts, image, x, y, style, extraSpace);
        } finally {
            TooltipHooks.tooltipStack = ItemStack.EMPTY;
        }
    }
}
