package com.leclowndu93150.thaumaturge.platform.neoforge.client.network;

import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadContext;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.NetworkRegistry;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/** Payload context for clientbound payloads. */
public record ClientPayloadContext(Minecraft client, PacketSender responseSender, Identifier payloadId) implements IPayloadContext {
    private ClientPacketListener packetListener() {
        return Objects.requireNonNull(client.getConnection(), "Not connected to a server");
    }

    @Override
    public PacketListener listener() {
        return packetListener();
    }

    @Override
    public Connection connection() {
        return packetListener().getConnection();
    }

    @Override
    public Player player() {
        if (client.player != null) {
            return client.player;
        }
        throw new UnsupportedOperationException("Cannot retrieve the client player outside of the play phase.");
    }

    @Override
    public void reply(CustomPacketPayload payload) {
        responseSender.sendPacket(payload);
    }

    @Override
    public void disconnect(Component reason) {
        connection().disconnect(reason);
    }

    @Override
    public CompletableFuture<Void> enqueueWork(Runnable task) {
        if (client.isSameThread()) {
            task.run();
            return CompletableFuture.completedFuture(null);
        }
        return guard(CompletableFuture.runAsync(task, client));
    }

    @Override
    public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
        if (client.isSameThread()) {
            return CompletableFuture.completedFuture(task.get());
        }
        return guard(CompletableFuture.supplyAsync(task, client));
    }

    @Override
    public PacketFlow flow() {
        return PacketFlow.CLIENTBOUND;
    }

    @Override
    public void handle(CustomPacketPayload payload) {
        NetworkRegistry.dispatch(payload, new ClientPayloadContext(client, responseSender, payload.type().id()), true);
    }

    private <T> CompletableFuture<T> guard(CompletableFuture<T> future) {
        return future.exceptionally(ex -> {
            NetworkRegistry.LOGGER.error("Failed to process a synchronized task of the payload: {}", payloadId, ex);
            return null;
        });
    }
}
