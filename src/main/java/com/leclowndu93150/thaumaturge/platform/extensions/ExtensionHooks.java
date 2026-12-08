package com.leclowndu93150.thaumaturge.platform.extensions;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.item.ItemEntity;

/** Hook points the extension mixins expose to other platform layers. */
public final class ExtensionHooks {
    /**
     * Extra lifetime (ticks) granted to an expiring {@link ItemEntity}; the events layer sets this to post
     * {@code ItemExpireEvent} (NeoForge {@code EventHooks.onItemExpire}).
     */
    public static volatile ToIntFunction<ItemEntity> itemExpireHandler = entity -> 0;

    private ExtensionHooks() {}
}
