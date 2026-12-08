package com.leclowndu93150.thaumaturge.platform.mixin.events.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.PlayerInteractEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    private GameType localPlayerMode;

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$breakBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState state = this.minecraft.level.getBlockState(pos);
        if (CommonHooks.fireBlockBreak(this.minecraft.level, this.localPlayerMode, this.minecraft.player, pos, state).isCanceled()) {
            cir.setReturnValue(false);
        }
    }

    /** Neo: the canDestroyBlock check is handled (and overridable) by the break event. */
    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;canDestroyBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Z"))
    private boolean thaumaturge$skipCanDestroy(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, Operation<Boolean> original) {
        return true;
    }

    @Inject(method = "performUseItemOn", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;localPlayerMode:Lnet/minecraft/world/level/GameType;", ordinal = 0), cancellable = true)
    private void thaumaturge$rightClickBlock(LocalPlayer player, InteractionHand hand, BlockHitResult blockHit, CallbackInfoReturnable<InteractionResult> cir, @Share("rightClick") LocalRef<PlayerInteractEvent.RightClickBlock> eventRef) {
        var event = CommonHooks.onRightClickBlock(player, hand, blockHit.getBlockPos(), blockHit);
        eventRef.set(event);
        if (event.isCanceled()) {
            cir.setReturnValue(event.getCancellationResult());
        }
    }

    @ModifyVariable(method = "performUseItemOn", at = @At("STORE"), name = "suppressUsingBlock")
    private boolean thaumaturge$useBlockResult(boolean suppress, @Share("rightClick") LocalRef<PlayerInteractEvent.RightClickBlock> eventRef) {
        var event = eventRef.get();
        if (event == null || event.getUseBlock() == TriState.DEFAULT) {
            return suppress;
        }
        return event.getUseBlock() == TriState.FALSE;
    }

    @Inject(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getCooldowns()Lnet/minecraft/world/item/ItemCooldowns;"), cancellable = true)
    private void thaumaturge$useItemResult(LocalPlayer player, InteractionHand hand, BlockHitResult blockHit, CallbackInfoReturnable<InteractionResult> cir, @Share("rightClick") LocalRef<PlayerInteractEvent.RightClickBlock> eventRef) {
        var event = eventRef.get();
        if (event != null && event.getUseItem() == TriState.FALSE) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
