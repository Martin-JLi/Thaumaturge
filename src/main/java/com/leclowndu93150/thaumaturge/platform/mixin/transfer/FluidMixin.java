package com.leclowndu93150.thaumaturge.platform.mixin.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.IFluidTypeHolder;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.DefaultResourceCache;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidTypeHolder, DefaultResourceCache {
    @Unique
    private volatile @Nullable Object thaumaturge$defaultResource;

    @Override
    public @Nullable Object thaumaturge$getDefaultResource() {
        return thaumaturge$defaultResource;
    }

    @Override
    public void thaumaturge$setDefaultResource(Object resource) {
        thaumaturge$defaultResource = resource;
    }
}
