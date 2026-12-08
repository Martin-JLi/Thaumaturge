package com.leclowndu93150.thaumaturge.platform.neoforge.network.registration;

import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadHandler;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.Nullable;

/**
 * Mirror of the NeoForge {@code PayloadRegistrar}. Play payloads are fully supported. Configuration and common
 * (play + configuration) registrations are not supported by this layer and throw.
 *
 * <p>Versions and the optional flag are recorded but not negotiated: Fabric does not refuse connections over
 * mismatched channel versions.
 */
public class PayloadRegistrar {
    private String version;
    private boolean optional = false;
    private HandlerThread thread = HandlerThread.MAIN;

    public PayloadRegistrar(String version) {
        this.version = version;
    }

    private PayloadRegistrar(PayloadRegistrar source) {
        this.version = source.version;
        this.optional = source.optional;
        this.thread = source.thread;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        register(type, codec, null, handler, Optional.of(PacketFlow.CLIENTBOUND));
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        register(type, codec, null, null, Optional.of(PacketFlow.CLIENTBOUND));
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        register(type, codec, handler, null, Optional.of(PacketFlow.SERVERBOUND));
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> serverHandler, @Nullable IPayloadHandler<T> clientHandler) {
        register(type, codec, serverHandler, clientHandler, Optional.empty());
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> serverHandler) {
        return this.playBidirectional(type, codec, serverHandler, null);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        throw unsupported(type);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        throw unsupported(type);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        throw unsupported(type);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        throw unsupported(type);
    }

    public PayloadRegistrar executesOn(HandlerThread thread) {
        PayloadRegistrar clone = new PayloadRegistrar(this);
        clone.thread = thread;
        return clone;
    }

    public PayloadRegistrar versioned(String version) {
        PayloadRegistrar clone = new PayloadRegistrar(this);
        clone.version = version;
        return clone;
    }

    public PayloadRegistrar optional() {
        PayloadRegistrar clone = new PayloadRegistrar(this);
        clone.optional = true;
        return clone;
    }

    private <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, @Nullable IPayloadHandler<T> serverHandler, @Nullable IPayloadHandler<T> clientHandler, Optional<PacketFlow> flow) {
        if (this.thread == HandlerThread.MAIN) {
            if (serverHandler != null) {
                serverHandler = new MainThreadPayloadHandler<>(serverHandler);
            }
            if (clientHandler != null) {
                clientHandler = new MainThreadPayloadHandler<>(clientHandler);
            }
        }
        NetworkRegistry.register(new PayloadRegistration<>(type, codec, serverHandler, clientHandler, flow, version, optional));
    }

    private static UnsupportedOperationException unsupported(CustomPacketPayload.Type<?> type) {
        return new UnsupportedOperationException("Configuration-phase payloads are not supported by the Fabric platform layer: " + type.id());
    }
}
