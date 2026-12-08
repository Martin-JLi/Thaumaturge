package com.leclowndu93150.thaumaturge.platform.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.internal.PoweredRailTypeHolder;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Replacement for NeoForge's {@code new PoweredRailBlock(Properties, boolean isPoweredRail)} constructor. */
public final class PoweredRailBlocks {
    private PoweredRailBlocks() {}

    public static PoweredRailBlock create(BlockBehaviour.Properties properties, boolean isPoweredRail) {
        PoweredRailBlock block = new PoweredRailBlock(properties);
        ((PoweredRailTypeHolder) block).thaumaturge$setActivator(!isPoweredRail);
        return block;
    }
}
