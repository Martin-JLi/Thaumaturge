package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IPoweredRailBlockExtension;
import com.leclowndu93150.thaumaturge.platform.extensions.internal.PoweredRailTypeHolder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PoweredRailBlock.class)
public abstract class PoweredRailBlockMixin implements IPoweredRailBlockExtension, PoweredRailTypeHolder {
    /** Explicit type from {@code PoweredRailBlocks.create}; vanilla rails derive it from their identity. */
    @Unique
    private @Nullable Boolean thaumaturge$activator;

    @Override
    public boolean isActivatorRail() {
        return this.thaumaturge$activator != null ? this.thaumaturge$activator : (Object) this == Blocks.ACTIVATOR_RAIL;
    }

    @Override
    public void thaumaturge$setActivator(boolean activator) {
        this.thaumaturge$activator = activator;
    }

    /** NeoForge: connect to any powered rail block of the same type, not just this exact block. */
    @WrapOperation(method = "isSameRailWithPower", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean thaumaturge$sameRailType(BlockState state, Object block, Operation<Boolean> original) {
        return state.getBlock() instanceof PoweredRailBlock other && other.isActivatorRail() == this.isActivatorRail();
    }
}
