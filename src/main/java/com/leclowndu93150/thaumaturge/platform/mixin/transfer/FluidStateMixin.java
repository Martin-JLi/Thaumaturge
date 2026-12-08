package com.leclowndu93150.thaumaturge.platform.mixin.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.IFluidStateTypeHolder;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidState.class)
public abstract class FluidStateMixin implements IFluidStateTypeHolder {}
