package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.ApiStatus;

/**
 * Event for registering {@link FluidModel}s. Fired once on the mod bus during client initialization; unbaked models are
 * forwarded to Fabric's {@link FluidRenderingRegistry}, which bakes them with the fluid models on every reload
 * (NeoForge posts this event per reload with a {@code MaterialBaker}).
 */
public final class RegisterFluidModelsEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterFluidModelsEvent() {}

    public void register(FluidModel.Unbaked model, Supplier<? extends Fluid> fluid) {
        this.register(model, fluid.get());
    }

    public void register(FluidModel.Unbaked model, Fluid fluid) {
        FluidRenderingRegistry.register(fluid, model);
    }

    public void register(FluidModel.Unbaked model, Supplier<? extends Fluid> stillFluid, Supplier<? extends Fluid> flowingFluid) {
        this.register(model, stillFluid.get(), flowingFluid.get());
    }

    public void register(FluidModel.Unbaked model, Fluid stillFluid, Fluid flowingFluid) {
        FluidRenderingRegistry.register(stillFluid, flowingFluid, model);
    }
}
