package com.leclowndu93150.thaumaturge.platform.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.TagsUpdatedEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.ChunkEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.minecraft.client.Minecraft;

/** Client-side half of {@link GameEventBridge}: common NeoForge events that also fire on the logical client. */
final class GameEventClientBridge {
    private GameEventClientBridge() {}

    static void init() {
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> NeoForge.EVENT_BUS.post(new ChunkEvent.Load(chunk, false)));
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> NeoForge.EVENT_BUS.post(new ChunkEvent.Unload(chunk)));
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> {
            if (client) {
                // NeoForge uses Connection#isMemoryConnection, which is true exactly for the integrated server.
                NeoForge.EVENT_BUS.post(new TagsUpdatedEvent.ClientPacketReceived(registries, Minecraft.getInstance().hasSingleplayerServer()));
            }
        });
    }
}
