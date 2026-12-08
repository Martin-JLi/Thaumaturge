package com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jspecify.annotations.Nullable;

/** Injected into {@code GuiGraphicsExtractor}: NeoForge's {@code peekScissorStack}. */
public interface IGuiGraphicsExtractorExtension {
    default @Nullable ScreenRectangle peekScissorStack() {
        return ((GuiGraphicsExtractor) this).scissorStack.peek();
    }
}
