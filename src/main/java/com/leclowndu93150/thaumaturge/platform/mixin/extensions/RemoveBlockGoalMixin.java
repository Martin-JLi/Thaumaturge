package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RemoveBlockGoal.class)
public abstract class RemoveBlockGoalMixin {
    @Shadow
    @Final
    private Mob removerMob;

    /** NeoForge: let the block decide whether it can be destroyed by the mob executing this goal. */
    @ModifyReturnValue(method = "isValidTarget", at = @At("RETURN"))
    private boolean thaumaturge$canEntityDestroy(boolean valid, LevelReader level, BlockPos pos) {
        return valid && level.getBlockState(pos).canEntityDestroy(level, pos, this.removerMob);
    }
}
