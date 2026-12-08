package com.leclowndu93150.thaumaturge.api.recipe;

import java.util.ArrayList;
import java.util.List;
import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;

/**
 * Lets addons register {@link IWorkbenchVisSource}s that help pay for arcane crafts. Posted once
 * during common setup to every mod's event bus, after all mods are constructed. Sources are
 * consulted in registration order.
 *
 * @since 1.0.0
 */
public final class RegisterWorkbenchVisSourcesEvent extends Event implements IModBusEvent {
    private final List<IWorkbenchVisSource> sources = new ArrayList<>();

    /**
     * Registers a vis source.
     *
     * @param source the source to add
     */
    public void register(IWorkbenchVisSource source) {
        sources.add(source);
    }

    /**
     * Returns the registered sources in registration order. Intended for the implementation that
     * posts the event; addons register through {@link #register}.
     *
     * @return an unmodifiable copy of the registered sources
     */
    public List<IWorkbenchVisSource> sources() {
        return List.copyOf(sources);
    }
}
