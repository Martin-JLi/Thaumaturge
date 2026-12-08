package com.leclowndu93150.thaumaturge.platform.neoforge.client.network;

import com.leclowndu93150.thaumaturge.platform.neoforge.entity.IEntityWithComplexSpawn;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.payload.AdvancedAddEntityPayload;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.NetworkRegistry;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.PayloadRegistration;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;

/** Client-only half of {@code NetworkBridge}: registers clientbound receivers. Only loaded on the physical client. */
public final class ClientNetworkRegistration {
    private ClientNetworkRegistration() {}

    public static void register(List<PayloadRegistration<?>> registrations) {
        for (PayloadRegistration<?> registration : registrations) {
            registerOne(registration);
        }
        ClientPlayNetworking.registerGlobalReceiver(AdvancedAddEntityPayload.TYPE,
                (payload, context) -> handleAdvancedAddEntity(payload, new ClientPayloadContext(context.client(), context.responseSender(), AdvancedAddEntityPayload.TYPE.id())));
    }

    private static <T extends CustomPacketPayload> void registerOne(PayloadRegistration<T> registration) {
        IPayloadHandler<T> handler = registration.clientHandler();
        if (handler == null || !registration.toClient()) {
            return;
        }
        ClientPlayNetworking.registerGlobalReceiver(registration.type(),
                (payload, context) -> handler.handle(payload, new ClientPayloadContext(context.client(), context.responseSender(), registration.type().id())));
    }

    // Runs on the main thread inside the pairing bundle, after the add-entity packet created the entity.
    private static void handleAdvancedAddEntity(AdvancedAddEntityPayload payload, ClientPayloadContext context) {
        try {
            Entity entity = context.player().level().getEntity(payload.entityId());
            if (entity instanceof IEntityWithComplexSpawn complexSpawn) {
                RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(payload.customPayload()), entity.registryAccess());
                try {
                    complexSpawn.readSpawnData(buf);
                } finally {
                    buf.release();
                }
            }
        } catch (Throwable t) {
            NetworkRegistry.LOGGER.error("Failed to handle advanced add entity from server.", t);
            context.disconnect(Component.literal("Failed to handle advanced add entity from server: " + t));
        }
    }
}
