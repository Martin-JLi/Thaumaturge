package com.leclowndu93150.thaumaturge.platform.network;

import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.network.ClientNetworkRegistration;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.ServerPayloadContext;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.payload.AdvancedAddEntityPayload;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.NetworkRegistry;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.PayloadRegistration;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

/**
 * Posts {@link RegisterPayloadHandlersEvent} and forwards the collected registrations to Fabric networking.
 *
 * <p>NeoForge transparently splits oversized payloads; Fabric only does so for payloads registered as "large", so
 * every payload is registered with a generous split limit (vanilla caps are 1 MiB clientbound, 32 KiB serverbound).
 */
public final class NetworkBridge {
    private static final int MAX_CLIENTBOUND_SIZE = 64 * 1024 * 1024;
    private static final int MAX_SERVERBOUND_SIZE = 1024 * 1024;

    private static volatile @Nullable MinecraftServer currentServer;

    private NetworkBridge() {}

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);

        ModLoader.postEvent(new RegisterPayloadHandlersEvent());
        List<PayloadRegistration<?>> registrations = NetworkRegistry.freeze();
        for (PayloadRegistration<?> registration : registrations) {
            registerCommon(registration);
        }
        // Sent inside the entity pairing bundle, which Fabric cannot split; spawn data is small.
        PayloadTypeRegistry.clientboundPlay().register(AdvancedAddEntityPayload.TYPE, AdvancedAddEntityPayload.STREAM_CODEC);

        if (Dist.current().isClient()) {
            // Only resolved (and the client class loaded) on the physical client.
            ClientNetworkRegistration.register(registrations);
        }
    }

    /** The running server (integrated or dedicated), or {@code null}; stands in for NeoForge's {@code ServerLifecycleHooks.getCurrentServer()}. */
    public static @Nullable MinecraftServer currentServer() {
        return currentServer;
    }

    private static <T extends CustomPacketPayload> void registerCommon(PayloadRegistration<T> registration) {
        if (registration.toClient()) {
            PayloadTypeRegistry.clientboundPlay().registerLarge(registration.type(), registration.codec(), MAX_CLIENTBOUND_SIZE);
        }
        if (registration.toServer()) {
            PayloadTypeRegistry.serverboundPlay().registerLarge(registration.type(), registration.codec(), MAX_SERVERBOUND_SIZE);
            IPayloadHandler<T> handler = registration.serverHandler();
            if (handler != null) {
                ServerPlayNetworking.registerGlobalReceiver(registration.type(),
                        (payload, context) -> handler.handle(payload, new ServerPayloadContext(context.server(), context.player(), context.responseSender(), registration.type().id())));
            }
        }
    }
}
