package com.leclowndu93150.thaumaturge.platform.neoforge.network.registration;

import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadHandler;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.Nullable;

/** A play-protocol payload registration collected from {@code RegisterPayloadHandlersEvent}. */
public record PayloadRegistration<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, @Nullable IPayloadHandler<T> serverHandler,
        @Nullable IPayloadHandler<T> clientHandler, Optional<PacketFlow> flow, String version, boolean optional) {
    public boolean toClient() {
        return flow.isEmpty() || flow.get() == PacketFlow.CLIENTBOUND;
    }

    public boolean toServer() {
        return flow.isEmpty() || flow.get() == PacketFlow.SERVERBOUND;
    }
}
