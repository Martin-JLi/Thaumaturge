package com.leclowndu93150.thaumaturge.api.aura;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.neoforge.capabilities.BlockCapability;
import org.jspecify.annotations.Nullable;

/**
 * Holder for the vis relay block capabilities.
 *
 * @since 1.0.0
 */
public final class VisRelayCapabilities {
    /**
     * Block capability for a vis relay network source. It has no context: relays query it without
     * a side.
     */
    public static final BlockCapability<IVisRelaySource, @Nullable Void> SOURCE = BlockCapability.createVoid(TTIds.rl("vis_relay_source"), IVisRelaySource.class);

    private VisRelayCapabilities() {}
}
