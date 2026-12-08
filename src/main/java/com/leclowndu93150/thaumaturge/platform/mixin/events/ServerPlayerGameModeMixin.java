package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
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
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.PlayerInteractEvent;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.util.TriState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    @Shadow
    protected ServerLevel level;
    @Shadow
    @Final
    protected ServerPlayer player;
    @Shadow
    private GameType gameModeForPlayer;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$leftClickBlock(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction, int maxY, int sequence, CallbackInfo ci) {
        if (CommonHooks.onLeftClickBlock(this.player, pos, direction, action).isCanceled()) {
            ci.cancel();
        }
    }

    /** Neo: the break event replaces the canDestroyBlock check (it is pre-cancelled when that check fails). */
    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;canDestroyBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Z"))
    private boolean thaumaturge$breakBlock(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, Operation<Boolean> original) {
        return !CommonHooks.fireBlockBreak(this.level, this.gameModeForPlayer, this.player, pos, state).isCanceled();
    }

    @Inject(method = "useItemOn", at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ServerPlayerGameMode;gameModeForPlayer:Lnet/minecraft/world/level/GameType;", ordinal = 0), cancellable = true)
    private void thaumaturge$rightClickBlock(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir, @Share("rightClick") LocalRef<PlayerInteractEvent.RightClickBlock> eventRef) {
        var event = CommonHooks.onRightClickBlock(player, hand, hitResult.getBlockPos(), hitResult);
        eventRef.set(event);
        if (event.isCanceled()) {
            cir.setReturnValue(event.getCancellationResult());
        }
    }

    /** Neo: RightClickBlock#getUseBlock overrides whether the block interaction runs. */
    @ModifyVariable(method = "useItemOn", at = @At("STORE"), name = "suppressUsingBlock")
    private boolean thaumaturge$useBlockResult(boolean suppress, @Share("rightClick") LocalRef<PlayerInteractEvent.RightClickBlock> eventRef) {
        var event = eventRef.get();
        if (event == null || event.getUseBlock() == TriState.DEFAULT) {
            return suppress;
        }
        return event.getUseBlock() == TriState.FALSE;
    }

    /** Neo: RightClickBlock#getUseItem == FALSE skips the item interaction. (TRUE does not bypass the cooldown check here.) */
    @Inject(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getCooldowns()Lnet/minecraft/world/item/ItemCooldowns;"), cancellable = true)
    private void thaumaturge$useItemResult(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir, @Share("rightClick") LocalRef<PlayerInteractEvent.RightClickBlock> eventRef) {
        var event = eventRef.get();
        if (event != null && event.getUseItem() == TriState.FALSE) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
