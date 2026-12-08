package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$useItemOnBlock(ItemStack itemStack, Level level, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        var context = new UseOnContext(level, player, hand, player.getItemInHand(hand).copy(), hitResult);
        var event = NeoForge.EVENT_BUS.post(new UseItemOnBlockEvent(context, UseItemOnBlockEvent.UsePhase.BLOCK));
        if (event.isCanceled()) {
            cir.setReturnValue(event.getCancellationResult());
        }
    }
}
