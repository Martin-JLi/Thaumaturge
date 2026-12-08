package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge: the wither asks the block ({@code IBlockExtension#canEntityDestroy}) instead of {@code WitherBoss.canDestroy}. */
@Mixin(WitherBoss.class)
public abstract class WitherBossMixin {
    @WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean thaumaturge$canEntityDestroy(BlockState state, Operation<Boolean> original, @Local(name = "blockPos") BlockPos pos) {
        WitherBoss self = (WitherBoss) (Object) this;
        return state.canEntityDestroy(self.level(), pos, self);
    }
}
