package com.leclowndu93150.thaumaturge.platform.fml;

import com.leclowndu93150.thaumaturge.platform.bus.EventBus;
import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;

public final class ModLoader {
    /** The mod-lifecycle bus. */
    public static final EventBus MOD_BUS = new EventBus("mod", IModBusEvent.class::isAssignableFrom);

    private ModLoader() {}

    public static <T extends Event> T postEvent(T event) {
        return MOD_BUS.post(event);
    }
}
