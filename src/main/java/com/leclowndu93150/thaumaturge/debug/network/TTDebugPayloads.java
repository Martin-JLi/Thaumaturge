package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TTIds.MODID)
public final class TTDebugPayloads {
    private TTDebugPayloads() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(TTIds.MODID + "_debug");
        registrar.playToClient(ClientboundToggleRaycastDebugPayload.TYPE, ClientboundToggleRaycastDebugPayload.STREAM_CODEC, (payload, context) -> ToggleRaycastDebugHandler.handle(payload, context));
        registrar.playToClient(ClientboundRaycastDebugPayload.TYPE, ClientboundRaycastDebugPayload.STREAM_CODEC, (payload, context) -> ToggleRaycastDebugHandler.handleServerRaycast(payload, context));
    }
}
