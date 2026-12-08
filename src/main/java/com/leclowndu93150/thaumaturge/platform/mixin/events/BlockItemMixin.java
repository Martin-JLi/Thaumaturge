package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.util.BlockSnapshot;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * NeoForge fires BlockEvent.EntityPlaceEvent on the server for blocks placed by an item use (snapshot capture in
 * CommonHooks#onPlaceItemIntoWorld) and restores the snapshot if cancelled. Here the event fires right after the block
 * is set, before placement side effects (setPlacedBy, sound, item consumption) run.
 */
@Mixin(BlockItem.class)
abstract class BlockItemMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean thaumaturge$entityPlace(BlockItem item, BlockPlaceContext context, BlockState state, Operation<Boolean> original) {
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return original.call(item, context, state);
        }
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, context.getClickedPos());
        if (!original.call(item, context, state)) {
            return false;
        }
        if (EventHooks.onBlockPlace(context.getPlayer(), snapshot, context.getClickedFace())) {
            snapshot.restore(snapshot.getFlags() | Block.UPDATE_CLIENTS);
            return false;
        }
        return true;
    }
}
