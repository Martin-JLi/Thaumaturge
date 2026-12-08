package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;

/** Mod-bus event to register data map types; posted from {@code CommonBridge.registerEarly()}. */
public class RegisterDataMapTypesEvent extends Event implements IModBusEvent {
    public RegisterDataMapTypesEvent() {}

    public <T, R> void register(DataMapType<R, T> type) {
        DataMapStore.register(type);
    }
}
