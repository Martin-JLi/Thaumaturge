package com.leclowndu93150.thaumaturge.platform;

import com.leclowndu93150.thaumaturge.platform.capabilities.CapabilityBridge;
import com.leclowndu93150.thaumaturge.platform.common.CommonBridge;
import com.leclowndu93150.thaumaturge.platform.events.GameEventBridge;
import com.leclowndu93150.thaumaturge.platform.network.NetworkBridge;

/** Order mirrors NeoForge: registration-style mod bus events first, then common setup. */
final class CommonLifecycle {
    private CommonLifecycle() {}

    static void init() {
        CommonBridge.registerEarly();
        NetworkBridge.init();
        CapabilityBridge.init();
        GameEventBridge.init();
        CommonBridge.setup();
    }
}
