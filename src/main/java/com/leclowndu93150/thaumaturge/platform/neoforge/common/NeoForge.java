package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import com.leclowndu93150.thaumaturge.platform.bus.EventBus;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;

public final class NeoForge {
    /** The game event bus. */
    public static final EventBus EVENT_BUS = new EventBus("game", type -> !IModBusEvent.class.isAssignableFrom(type));

    private NeoForge() {}
}
