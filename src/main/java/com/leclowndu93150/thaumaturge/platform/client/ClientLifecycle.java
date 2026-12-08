package com.leclowndu93150.thaumaturge.platform.client;

public final class ClientLifecycle {
    private ClientLifecycle() {}

    public static void init() {
        ClientEventBridge.init();
    }
}
