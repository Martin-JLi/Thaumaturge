package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.internal.FreshBlockEntityTracker;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelMixin implements FreshBlockEntityTracker {
    /** NeoForge: horizontal neighbours first, then vertical ones. */
    @Unique
    private static final Direction[] NEIGHBOR_UPDATE_LIST = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.DOWN, Direction.UP};

    @Shadow
    private boolean tickingBlockEntities;

    @Unique
    private final List<BlockEntity> thaumaturge$freshBlockEntities = new ArrayList<>();
    @Unique
    private final List<BlockEntity> thaumaturge$pendingFreshBlockEntities = new ArrayList<>();

    @Override
    public void thaumaturge$addFreshBlockEntities(Collection<BlockEntity> blockEntities) {
        if (this.tickingBlockEntities) {
            this.thaumaturge$pendingFreshBlockEntities.addAll(blockEntities);
        } else {
            this.thaumaturge$freshBlockEntities.addAll(blockEntities);
        }
    }

    /** NeoForge: call {@code BlockEntity#onLoad()} on newly added block entities before ticking them. */
    @Inject(method = "tickBlockEntities", at = @At("HEAD"))
    private void thaumaturge$onLoadFreshBlockEntities(CallbackInfo ci) {
        if (!this.thaumaturge$pendingFreshBlockEntities.isEmpty()) {
            this.thaumaturge$freshBlockEntities.addAll(this.thaumaturge$pendingFreshBlockEntities);
            this.thaumaturge$pendingFreshBlockEntities.clear();
        }
        if (!this.thaumaturge$freshBlockEntities.isEmpty()) {
            // Swap first: onLoad may add further block entities, which then wait for the next tick like on NeoForge.
            List<BlockEntity> fresh = new ArrayList<>(this.thaumaturge$freshBlockEntities);
            this.thaumaturge$freshBlockEntities.clear();
            for (BlockEntity blockEntity : fresh) {
                if (!blockEntity.isRemoved() && blockEntity.hasLevel()) {
                    blockEntity.onLoad();
                }
            }
        }
    }

    /**
     * NeoForge: notify all six neighbours via {@code IBlockExtension#onNeighborChange} when a block entity changes.
     * Unlike NeoForge, vanilla's comparator updates are left horizontal-only and run after these calls.
     */
    @Inject(method = "updateNeighbourForOutputSignal", at = @At("HEAD"))
    private void thaumaturge$onNeighborChange(BlockPos pos, Block changedBlock, CallbackInfo ci) {
        Level self = (Level) (Object) this;
        for (Direction direction : NEIGHBOR_UPDATE_LIST) {
            BlockPos relativePos = pos.relative(direction);
            if (self.hasChunkAt(relativePos)) {
                self.getBlockState(relativePos).onNeighborChange(self, relativePos, pos);
            }
        }
    }
}
