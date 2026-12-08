package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BreakDoorGoal.class)
public abstract class BreakDoorGoalMixin extends DoorInteractGoal {
    private BreakDoorGoalMixin(Mob mob) {
        super(mob);
    }

    /** NeoForge {@code CommonHooks.canEntityDestroy}: the door must be loaded and allow being destroyed by this mob. */
    @ModifyReturnValue(method = "canUse", at = @At("RETURN"))
    private boolean thaumaturge$canEntityDestroy(boolean canUse) {
        if (!canUse) {
            return false;
        }
        Level level = this.mob.level();
        return level.isLoaded(this.doorPos) && level.getBlockState(this.doorPos).canEntityDestroy(level, this.doorPos, this.mob);
    }
}
