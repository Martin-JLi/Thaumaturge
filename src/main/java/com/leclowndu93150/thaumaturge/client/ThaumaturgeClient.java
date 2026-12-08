package com.leclowndu93150.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.accessory.AccessoryClient;
import com.leclowndu93150.thaumaturge.platform.PlatformBootstrap;
import net.fabricmc.api.ClientModInitializer;

public final class ThaumaturgeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PlatformBootstrap.clientInit();
        AccessoryClient.init();
    }
}
