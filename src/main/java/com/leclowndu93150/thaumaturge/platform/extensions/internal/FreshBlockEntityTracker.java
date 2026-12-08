package com.leclowndu93150.thaumaturge.platform.extensions.internal;

import java.util.Collection;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Internal: NeoForge's {@code Level#addFreshBlockEntities}, implemented by {@code LevelMixin}. */
public interface FreshBlockEntityTracker {
    void thaumaturge$addFreshBlockEntities(Collection<BlockEntity> blockEntities);
}
