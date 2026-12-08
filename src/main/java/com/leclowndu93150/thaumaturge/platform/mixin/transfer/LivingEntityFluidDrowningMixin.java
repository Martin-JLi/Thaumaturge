package com.leclowndu93150.thaumaturge.platform.mixin.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * NeoForge lets a non-vanilla {@link FluidType} drown entities ({@code FluidType#canDrownIn}); vanilla only drowns in
 * water. Treat "eyes in a drowning mod fluid" like "eyes in water" for the air-supply logic of {@code baseTick}.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityFluidDrowningMixin {
    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0))
    private boolean thaumaturge$drownInFluidType(boolean inWater) {
        if (inWater)
            return true;
        LivingEntity self = (LivingEntity) (Object) this;
        BlockPos eyePos = BlockPos.containing(self.getX(), self.getEyeY(), self.getZ());
        FluidState state = self.level().getFluidState(eyePos);
        if (state.isEmpty())
            return false;
        FluidType type = state.getFluidType();
        if (type.isAir() || type.isVanilla() || !type.canDrownIn(self))
            return false;
        return self.getEyeY() < eyePos.getY() + state.getHeight(self.level(), eyePos);
    }
}
