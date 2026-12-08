package com.leclowndu93150.thaumaturge.platform.neoforge.fluids;

import net.minecraft.world.level.material.Fluid;

/**
 * Injected into {@link Fluid} (NeoForge's {@code IFluidExtension#getFluidType}). {@link BaseFlowingFluid} overrides
 * it; other fluids get the vanilla or Fabric-attribute derived type from {@link VanillaFluidTypes#forFluid}.
 */
public interface IFluidTypeHolder {
    default FluidType getFluidType() {
        return VanillaFluidTypes.forFluid((Fluid) this);
    }
}
