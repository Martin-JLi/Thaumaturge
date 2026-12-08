package com.leclowndu93150.thaumaturge.platform.common;

import com.leclowndu93150.thaumaturge.platform.fml.config.ConfigSync;
import com.leclowndu93150.thaumaturge.platform.fml.config.ConfigTracker;
import com.leclowndu93150.thaumaturge.platform.fml.config.ModConfig;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.DataMapSync;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client-side receivers of the common platform (synced server configs and data maps). Loaded on the client only. */
final class CommonClientBridge {
    private CommonClientBridge() {}

    static void init() {
        ClientConfigurationNetworking.registerGlobalReceiver(ConfigSync.ConfigFilePayload.TYPE, (payload, context) -> ConfigTracker.acceptSyncedConfig(payload.fileName(), payload.contents()));
        ClientPlayNetworking.registerGlobalReceiver(ConfigSync.ConfigFilePayload.TYPE, (payload, context) -> ConfigTracker.acceptSyncedConfig(payload.fileName(), payload.contents()));
        ClientPlayNetworking.registerGlobalReceiver(DataMapSync.Payload.TYPE, (payload, context) -> DataMapSync.receive(payload, context.player().registryAccess()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            // Synced server configs only live for the connection (the integrated server unloads its own on stop).
            if (client.getSingleplayerServer() == null) {
                ConfigTracker.unloadConfigs(ModConfig.Type.SERVER);
            }
        });
    }
}
