package com.leclowndu93150.thaumaturge.client.golem;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.seals.ClientSealHolder;
import com.leclowndu93150.thaumaturge.network.ClientboundSealPayload;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientPlayerNetworkEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.ChunkEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.LevelEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class SealClientHandler {
    private SealClientHandler() {}

    public static void handle(ClientboundSealPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.seal().isPresent()) {
                ClientSealHolder.put(payload.seal().get());
            } else {
                ClientSealHolder.remove(payload.pos());
            }
        });
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientSealHolder.forgetChunk(event.getChunk().getPos());
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientSealHolder.clear();
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientSealHolder.clear();
    }
}
