package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @Shadow
    public abstract Block getBlock();

    @Shadow
    protected abstract BlockState asState();

    /** NeoForge: state-sensitive push reaction from {@code IBlockExtension#getPistonPushReaction(BlockState)}. */
    @Inject(method = "getPistonPushReaction", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$blockPushReaction(CallbackInfoReturnable<PushReaction> cir) {
        PushReaction reaction = this.getBlock().getPistonPushReaction(this.asState());
        if (reaction != null) {
            cir.setReturnValue(reaction);
        }
    }
}
