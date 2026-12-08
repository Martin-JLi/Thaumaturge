package com.leclowndu93150.thaumaturge.platform.neoforge.network.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.PayloadRegistrar;

/** Posted on the mod bus during common init ({@code NetworkBridge.init()}) to collect payload registrations. */
public class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    public RegisterPayloadHandlersEvent() {}

    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(version);
    }
}
