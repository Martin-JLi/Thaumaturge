package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge: treat modded {@link PoweredRailBlock}s like vanilla powered/activator rails, by their rail type. */
@Mixin({AbstractMinecart.class, NewMinecartBehavior.class, OldMinecartBehavior.class})
public abstract class MinecartRailTypeMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"), require = 0)
    private boolean thaumaturge$railType(BlockState state, Block block, Operation<Boolean> original) {
        if (block == Blocks.POWERED_RAIL) {
            return state.getBlock() instanceof PoweredRailBlock rail && !rail.isActivatorRail();
        }
        if (block == Blocks.ACTIVATOR_RAIL) {
            return state.getBlock() instanceof PoweredRailBlock rail && rail.isActivatorRail();
        }
        return original.call(state, block);
    }
}
