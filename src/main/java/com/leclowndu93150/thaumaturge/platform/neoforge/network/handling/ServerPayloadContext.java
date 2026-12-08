package com.leclowndu93150.thaumaturge.platform.neoforge.network.handling;

import com.leclowndu93150.thaumaturge.platform.mixin.network.ServerCommonPacketListenerImplAccessor;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.registration.NetworkRegistry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Payload context for serverbound payloads, built from Fabric's {@code ServerPlayNetworking.Context}. */
public record ServerPayloadContext(MinecraftServer server, ServerPlayer player, PacketSender responseSender, Identifier payloadId) implements IPayloadContext {
    @Override
    public PacketListener listener() {
        return player.connection;
    }

    @Override
    public Connection connection() {
        return ((ServerCommonPacketListenerImplAccessor) player.connection).thaumaturge$getConnection();
    }

    @Override
    public void reply(CustomPacketPayload payload) {
        responseSender.sendPacket(payload);
    }

    @Override
    public void disconnect(Component reason) {
        player.connection.disconnect(reason);
    }

    @Override
    public CompletableFuture<Void> enqueueWork(Runnable task) {
        if (server.packetProcessor().isSameThread()) {
            task.run();
            return CompletableFuture.completedFuture(null);
        }
        return guard(CompletableFuture.runAsync(task, server));
    }

    @Override
    public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
        if (server.packetProcessor().isSameThread()) {
            return CompletableFuture.completedFuture(task.get());
        }
        return guard(CompletableFuture.supplyAsync(task, server));
    }

    @Override
    public PacketFlow flow() {
        return PacketFlow.SERVERBOUND;
    }

    @Override
    public void handle(CustomPacketPayload payload) {
        NetworkRegistry.dispatch(payload, new ServerPayloadContext(server, player, responseSender, payload.type().id()), false);
    }

    private <T> CompletableFuture<T> guard(CompletableFuture<T> future) {
        return future.exceptionally(ex -> {
            NetworkRegistry.LOGGER.error("Failed to process a synchronized task of the payload: {}", payloadId, ex);
            return null;
        });
    }
}
