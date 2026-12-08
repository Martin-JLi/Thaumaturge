package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.IGuiGraphicsExtractorExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;

/** Makes the injected {@link IGuiGraphicsExtractorExtension} exist at runtime. */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorExtensionMixin implements IGuiGraphicsExtractorExtension {}
