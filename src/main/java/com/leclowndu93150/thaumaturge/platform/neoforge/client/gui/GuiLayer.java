package com.leclowndu93150.thaumaturge.platform.neoforge.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A GUI layer. Layers are registered in {@link com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterGuiLayersEvent}. */
@FunctionalInterface
public interface GuiLayer {
    void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker);
}
