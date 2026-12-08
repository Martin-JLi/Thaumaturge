package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.ApiStatus;

/**
 * Event for registering {@link PictureInPictureRenderer}s. Fired once on the mod bus during client initialization;
 * factories are forwarded to Fabric's {@link PictureInPictureRendererRegistry}, which creates the renderers when the
 * {@code GuiRenderer} is constructed.
 */
public final class RegisterPictureInPictureRenderersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterPictureInPictureRenderersEvent() {}

    public <T extends PictureInPictureRenderState> void register(Class<T> stateClass, Supplier<PictureInPictureRenderer<T>> factory) {
        PictureInPictureRendererRegistry.register(context -> factory.get());
    }
}
