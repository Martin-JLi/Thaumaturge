package com.leclowndu93150.thaumaturge.platform.neoforge.fluids;

import net.minecraft.world.level.material.FluidState;

/** Injected into {@link FluidState} (NeoForge's {@code IFluidStateExtension#getFluidType}). */
public interface IFluidStateTypeHolder {
    default FluidType getFluidType() {
        return ((FluidState) this).getType().getFluidType();
    }
}
