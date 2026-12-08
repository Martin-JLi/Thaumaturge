package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fluid;

import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidStack;
import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidType;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.TransferPreconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.DefaultResourceCache;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.DataComponentHolderResource;
import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/** Immutable fluid variant: a fluid plus a data component patch, without an amount. */
public final class FluidResource implements DataComponentHolderResource<Fluid> {
    public static final FluidResource EMPTY = new FluidResource(FluidStack.EMPTY);

    public static final Codec<FluidResource> CODEC = FluidStack.fixedAmountCodec(FluidType.BUCKET_VOLUME).xmap(FluidResource::of, resource -> resource.toStack(FluidType.BUCKET_VOLUME));
    public static final Codec<FluidResource> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(optional -> optional.orElse(FluidResource.EMPTY),
            resource -> resource.isEmpty() ? Optional.empty() : Optional.of(resource));
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidResource> STREAM_CODEC = StreamCodec.composite(FluidStack.FLUID_HOLDER_STREAM_CODEC, FluidResource::typeHolder,
            DataComponentPatch.STREAM_CODEC, FluidResource::getComponentsPatch, FluidResource::of);

    public static FluidResource of(FluidStack stack) {
        if (stack.isEmpty() || stack.isComponentsPatchEmpty()) {
            return of(stack.getFluid());
        }
        return new FluidResource(stack.copyWithAmount(FluidType.BUCKET_VOLUME));
    }

    public static FluidResource of(Fluid fluid) {
        if (fluid == Fluids.EMPTY)
            return EMPTY;
        DefaultResourceCache cache = (DefaultResourceCache) fluid;
        Object cached = cache.thaumaturge$getDefaultResource();
        if (cached == null) {
            cached = new FluidResource(new FluidStack(fluid, FluidType.BUCKET_VOLUME));
            cache.thaumaturge$setDefaultResource(cached);
        }
        return (FluidResource) cached;
    }

    public static FluidResource of(Fluid fluid, DataComponentPatch patch) {
        return of(fluid.builtInRegistryHolder(), patch);
    }

    public static FluidResource of(Holder<Fluid> fluid) {
        return of(fluid.value());
    }

    public static FluidResource of(Holder<Fluid> holder, DataComponentPatch patch) {
        if (holder.value() == Fluids.EMPTY || patch.isEmpty()) {
            return of(holder.value());
        }
        return new FluidResource(new FluidStack(holder, FluidType.BUCKET_VOLUME, patch));
    }

    /** Conversion from a Fabric fluid variant. */
    public static FluidResource of(FluidVariant variant) {
        return variant.isBlank() ? EMPTY : of(variant.getFluid(), variant.getComponentsPatch());
    }

    private final FluidStack innerStack;
    private @Nullable FluidVariant variant;

    private FluidResource(FluidStack stack) {
        this.innerStack = stack;
    }

    /** {@return the equivalent Fabric fluid variant} */
    public FluidVariant toVariant() {
        FluidVariant v = variant;
        if (v == null) {
            v = isEmpty() ? FluidVariant.blank() : FluidVariant.of(innerStack.getFluid(), innerStack.getComponentsPatch());
            variant = v;
        }
        return v;
    }

    @Override
    public Fluid value() {
        return innerStack.getFluid();
    }

    public Fluid getFluid() {
        return value();
    }

    @Override
    public Holder<Fluid> typeHolder() {
        return innerStack.typeHolder();
    }

    public FluidType getFluidType() {
        return innerStack.getFluidType();
    }

    @Override
    public boolean isEmpty() {
        return innerStack.isEmpty();
    }

    @Override
    public FluidResource withMergedPatch(DataComponentPatch patch) {
        if (isEmpty() || patch.isEmpty())
            return this;
        FluidStack stack = innerStack.copy();
        stack.applyComponents(patch);
        return FluidResource.of(stack);
    }

    @Override
    public <D> FluidResource with(DataComponentType<D> type, @Nullable D data) {
        if (isEmpty())
            return FluidResource.EMPTY;
        if (Objects.equals(get(type), data))
            return this;
        FluidStack stack = innerStack.copy();
        stack.set(type, data);
        return FluidResource.of(stack);
    }

    @Override
    public <D> FluidResource with(Supplier<? extends DataComponentType<D>> type, @Nullable D data) {
        return with(type.get(), data);
    }

    @Override
    public FluidResource without(DataComponentType<?> type) {
        if (isEmpty())
            return FluidResource.EMPTY;
        if (get(type) == null)
            return this;
        FluidStack stack = innerStack.copy();
        stack.remove(type);
        return FluidResource.of(stack);
    }

    @Override
    public FluidResource without(Supplier<? extends DataComponentType<?>> type) {
        return without(type.get());
    }

    @Override
    public DataComponentMap getComponents() {
        return innerStack.immutableComponents();
    }

    @Override
    public DataComponentPatch getComponentsPatch() {
        return innerStack.getComponentsPatch();
    }

    public FluidStack toStack(int amount) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0)
            return FluidStack.EMPTY;
        return innerStack.copyWithAmount(amount);
    }

    @Override
    public boolean isComponentsPatchEmpty() {
        return innerStack.isComponentsPatchEmpty();
    }

    public boolean is(FluidType fluidType) {
        return innerStack.is(fluidType);
    }

    public boolean matches(FluidStack stack) {
        return FluidStack.isSameFluidSameComponents(stack, innerStack);
    }

    public boolean test(Predicate<FluidStack> predicate) {
        return predicate.test(innerStack);
    }

    public Component getHoverName() {
        return innerStack.getHoverName();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        return FluidStack.isSameFluidSameComponents(innerStack, ((FluidResource) obj).innerStack);
    }

    @Override
    public int hashCode() {
        return FluidStack.hashFluidAndComponents(innerStack);
    }

    @Override
    public String toString() {
        return getFluidType() + " [" + getComponentsPatch().size() + "]";
    }
}
