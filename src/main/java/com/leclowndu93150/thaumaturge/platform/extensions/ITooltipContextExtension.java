package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** NeoForge patch method on {@code Item.TooltipContext}; the level-backed context returns its level. */
public interface ITooltipContextExtension {
    default @Nullable Level level() {
        return null;
    }
}
