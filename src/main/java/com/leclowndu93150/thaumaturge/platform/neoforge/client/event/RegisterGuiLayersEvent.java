package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.gui.GuiLayer;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.gui.VanillaGuiLayers;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

/**
 * Allows users to register custom {@link GuiLayer layers} for GUI rendering.
 *
 * <p>On Fabric, layers are forwarded to {@link HudElementRegistry}; NeoForge vanilla layer ids are translated to the
 * matching Fabric {@code VanillaHudElements} ids by {@link VanillaGuiLayers#toFabric(Identifier)}.
 */
public class RegisterGuiLayersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterGuiLayersEvent() {}

    /** Registers a layer that renders below all others. */
    public void registerBelowAll(Identifier id, GuiLayer layer) {
        HudElementRegistry.addFirst(id, toHud(layer));
    }

    /** Registers a layer that renders below another. */
    public void registerBelow(Identifier other, Identifier id, GuiLayer layer) {
        HudElementRegistry.attachElementBefore(VanillaGuiLayers.toFabric(other), id, toHud(layer));
    }

    /** Registers a layer that renders above another. */
    public void registerAbove(Identifier other, Identifier id, GuiLayer layer) {
        HudElementRegistry.attachElementAfter(VanillaGuiLayers.toFabric(other), id, toHud(layer));
    }

    /** Registers a layer that renders above all others. */
    public void registerAboveAll(Identifier id, GuiLayer layer) {
        HudElementRegistry.addLast(id, toHud(layer));
    }

    /** Replaces an existing layer. */
    public void replaceLayer(Identifier id, GuiLayer replacement) {
        wrapLayer(id, ignored -> replacement);
    }

    /** Wraps an existing layer. */
    public void wrapLayer(Identifier id, UnaryOperator<GuiLayer> wrapper) {
        HudElementRegistry.replaceElement(VanillaGuiLayers.toFabric(id), existing -> toHud(wrapper.apply(existing::extractRenderState)));
    }

    private static HudElement toHud(GuiLayer layer) {
        return layer::render;
    }
}
