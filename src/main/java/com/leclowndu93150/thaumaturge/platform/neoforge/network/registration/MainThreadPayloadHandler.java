package com.leclowndu93150.thaumaturge.platform.neoforge.network.registration;

import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadContext;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadHandler;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * NeoForge runs {@link HandlerThread#MAIN} handlers via {@code enqueueWork}, whose future logs and swallows
 * exceptions. Fabric already invokes receivers on the main thread, so this keeps the hop (a no-op there) and the
 * exception guard.
 */
record MainThreadPayloadHandler<T extends CustomPacketPayload>(IPayloadHandler<T> handler) implements IPayloadHandler<T> {
    @Override
    public void handle(T payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                handler.handle(payload, context);
            } catch (Throwable t) {
                NetworkRegistry.LOGGER.error("Failed to process a synchronized task of the payload: {}", payload.type().id(), t);
            }
        });
    }
}
