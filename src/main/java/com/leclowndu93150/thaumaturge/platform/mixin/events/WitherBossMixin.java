package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WitherBoss.class)
abstract class WitherBossMixin {
    @ModifyExpressionValue(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean thaumaturge$destroyBlock(boolean canDestroy, @Local BlockPos blockPos, @Local BlockState state) {
        return canDestroy && EventHooks.onEntityDestroyBlock((WitherBoss) (Object) this, blockPos, state);
    }
}
