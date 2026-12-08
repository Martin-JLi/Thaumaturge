package com.leclowndu93150.thaumaturge.platform.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * Mirror of NeoForge's {@code IPayloadContext}. Only the play protocol is supported, so {@link #protocol()} is
 * always {@link ConnectionProtocol#PLAY}. {@link #listener()} returns the vanilla packet listener (NeoForge returns
 * its own {@code ICommonPacketListener} extension).
 */
public interface IPayloadContext {
    PacketListener listener();

    Connection connection();

    Player player();

    void reply(CustomPacketPayload payload);

    void disconnect(Component reason);

    /** Runs the task on the main thread of the receiving side; runs it immediately when already on that thread. */
    CompletableFuture<Void> enqueueWork(Runnable task);

    <T> CompletableFuture<T> enqueueWork(Supplier<T> task);

    PacketFlow flow();

    default ConnectionProtocol protocol() {
        return ConnectionProtocol.PLAY;
    }

    /** Dispatches the payload to the handler registered for it on this side, as if it had been received. */
    void handle(CustomPacketPayload payload);
}
