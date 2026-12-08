package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import org.jetbrains.annotations.ApiStatus;

/**
 * Event to register client-side reload listeners. Fired once on the mod bus during client initialization.
 *
 * <p>On Fabric, listeners are forwarded to Fabric's client {@link ResourceLoader}. Unlike NeoForge, this event does not
 * extend {@code SortedReloadListenerEvent}; dependencies are expressed with Fabric listener ids (vanilla listeners use
 * Fabric's {@code ResourceReloaderKeys.Client} ids rather than NeoForge's {@code VanillaClientListeners}).
 */
public class AddClientReloadListenersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public AddClientReloadListenersEvent() {}

    /** Adds a new reload listener with the given key. */
    public void addListener(Identifier key, PreparableReloadListener listener) {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(key, listener);
    }

    /** Requires that the listener {@code first} runs before {@code second}. */
    public void addDependency(Identifier first, Identifier second) {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).addListenerOrdering(first, second);
    }
}
