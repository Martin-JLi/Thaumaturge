package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fluid;

import com.google.common.base.Preconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.capabilities.Capabilities;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.SoundActions;
import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidStack;
import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidType;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandlerUtil;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.access.ItemAccess;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.ResourceStack;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.RootCommitJournal;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Fluid interaction helpers (the subset of NeoForge's {@code FluidUtil} used by Thaumaturge). */
public final class FluidUtil {
    private FluidUtil() {}

    public static FluidStack getStack(ResourceHandler<FluidResource> handler, int index) {
        FluidResource resource = handler.getResource(index);
        return resource.isEmpty() ? FluidStack.EMPTY : resource.toStack(handler.getAmountAsInt(index));
    }

    public static FluidStack getFirstStackContained(ItemStack stack) {
        if (stack.isEmpty()) {
            return FluidStack.EMPTY;
        }
        ResourceHandler<FluidResource> handler = ItemAccess.forStack(stack).oneByOne().getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) {
            return FluidStack.EMPTY;
        }
        int size = handler.size();
        for (int index = 0; index < size; ++index) {
            FluidStack contained = getStack(handler, index);
            if (!contained.isEmpty()) {
                return contained;
            }
        }
        return FluidStack.EMPTY;
    }

    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, Level level, BlockPos pos, @Nullable Direction side) {
        return interactWithFluidHandler(player, hand, level, pos, side, null);
    }

    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, Level level, BlockPos pos, @Nullable Direction side, @Nullable TransactionContext transaction) {
        Preconditions.checkNotNull(level);
        Preconditions.checkNotNull(pos);
        ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, pos, side);
        return handler != null && interactWithFluidHandler(player, hand, pos, handler, transaction);
    }

    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, @Nullable BlockPos pos, ResourceHandler<FluidResource> handler) {
        return interactWithFluidHandler(player, hand, pos, handler, null);
    }

    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, @Nullable BlockPos pos, ResourceHandler<FluidResource> handler, @Nullable TransactionContext transaction) {
        ItemAccess access = ItemAccess.forPlayerInteraction(player, hand).oneByOne();
        ResourceHandler<FluidResource> handHandler = access.getCapability(Capabilities.Fluid.ITEM);
        if (handHandler == null) {
            return false;
        }
        return moveWithSound(handler, handHandler, player.level(), pos, player, transaction, true) != null
                || moveWithSound(handHandler, handler, player.level(), pos, player, transaction, false) != null;
    }

    private static @Nullable ResourceStack<FluidResource> moveWithSound(ResourceHandler<FluidResource> from, ResourceHandler<FluidResource> to, Level level, @Nullable BlockPos pos, @Nullable Player player, @Nullable TransactionContext transaction, boolean pickup) {
        ResourceStack<FluidResource> moved = ResourceHandlerUtil.moveFirst(from, to, resource -> true, Integer.MAX_VALUE, transaction);
        if (moved != null) {
            Vec3 position = pos != null ? Vec3.atCenterOf(pos) : new Vec3(player.getX(), player.getY() + 0.5, player.getZ());
            FluidResource resource = moved.resource();
            if (transaction == null) {
                triggerSoundAndGameEvent(resource, level, position, player, pickup);
            } else {
                new RootCommitJournal(() -> triggerSoundAndGameEvent(resource, level, position, player, pickup)).updateSnapshots(transaction);
            }
        }
        return moved;
    }

    public static void triggerSoundAndGameEvent(FluidResource resource, Level level, Vec3 position, @Nullable Player player, boolean pickup) {
        FluidStack stack = resource.toStack(FluidType.BUCKET_VOLUME);
        SoundEvent sound = resource.getFluidType().getSound(stack, pickup ? SoundActions.BUCKET_FILL : SoundActions.BUCKET_EMPTY);
        if (sound != null) {
            level.playSound(null, position.x, position.y, position.z, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        level.gameEvent(player, pickup ? GameEvent.FLUID_PICKUP : GameEvent.FLUID_PLACE, position);
    }
}
