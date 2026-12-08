package com.leclowndu93150.thaumaturge.platform.neoforge.client.network;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Mirror of the NeoForge 26.3 {@code ClientPacketDistributor}. */
public final class ClientPacketDistributor {
    private ClientPacketDistributor() {}

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        ClientPacketListener listener = Objects.requireNonNull(Minecraft.getInstance().getConnection());
        Objects.requireNonNull(payload, "Cannot send null payload");
        listener.send(new ServerboundCustomPayloadPacket(payload));
        for (CustomPacketPayload otherPayload : payloads) {
            Objects.requireNonNull(otherPayload, "Cannot send null payload");
            listener.send(new ServerboundCustomPayloadPacket(otherPayload));
        }
    }
}
