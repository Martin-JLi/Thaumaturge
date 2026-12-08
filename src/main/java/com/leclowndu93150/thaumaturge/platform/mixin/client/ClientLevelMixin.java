package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.common.IClientBlockExtensions;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** {@link IClientBlockExtensions} destroy/hit particle and hit sound hooks, as in NeoForge's ClientLevel patch. */
@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapOperation(method = "addDestroyBlockEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;shouldSpawnTerrainParticles()Z"))
    private boolean thaumaturge$addDestroyEffects(BlockState state, Operation<Boolean> original, BlockPos pos, BlockState blockState) {
        return !IClientBlockExtensions.of(state).addDestroyEffects(state, (ClientLevel) (Object) this, pos, this.minecraft.particleEngine);
    }

    @WrapOperation(method = "addBreakingBlockEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;shouldSpawnTerrainParticles()Z"))
    private boolean thaumaturge$addHitEffects(BlockState state, Operation<Boolean> original, BlockPos pos, Direction direction, boolean playSound) {
        return !IClientBlockExtensions.of(state).addHitEffects(state, (ClientLevel) (Object) this, pos, direction, this.minecraft.particleEngine);
    }

    @WrapWithCondition(method = "addBreakingBlockEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;playBreakingSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private boolean thaumaturge$playHitSound(ClientLevel level, BlockPos soundPos, BlockState state, BlockPos pos, Direction direction, boolean playSound) {
        return !IClientBlockExtensions.of(state).playHitSound(state, level, pos, direction, this.minecraft.getSoundManager());
    }
}
