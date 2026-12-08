package com.leclowndu93150.thaumaturge.platform.neoforge.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/**
 * Mutable stack of fluid with an amount in millibuckets, mirroring NeoForge's {@code FluidStack}. Fluids have no
 * default components on Fabric, so the prototype map is empty unless the fluid holder has bound components.
 */
public final class FluidStack implements DataComponentHolder, TypedInstance<Fluid> {
    public static final Codec<Holder<Fluid>> FLUID_HOLDER_CODEC = BuiltInRegistries.FLUID.holderByNameCodec()
            .validate(fluid -> fluid.is(Fluids.EMPTY.builtInRegistryHolder()) ? DataResult.error(() -> "Fluid must not be minecraft:empty") : DataResult.success(fluid));
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Fluid>> FLUID_HOLDER_STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.FLUID);

    public static final MapCodec<FluidStack> MAP_CODEC = MapCodec
            .recursive("FluidStack",
                    c -> RecordCodecBuilder
                            .mapCodec(instance -> instance
                                    .group(FLUID_HOLDER_CODEC.fieldOf("id").forGetter(FluidStack::typeHolder), ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
                                            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch))
                                    .apply(instance, FluidStack::new)));
    public static final Codec<FluidStack> CODEC = Codec.lazyInitialized(MAP_CODEC::codec);
    public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(optional -> optional.orElse(FluidStack.EMPTY),
            stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));

    public static Codec<FluidStack> fixedAmountCodec(int amount) {
        return Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance
                .group(FLUID_HOLDER_CODEC.fieldOf("id").forGetter(FluidStack::typeHolder),
                        DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch))
                .apply(instance, (holder, patch) -> new FluidStack(holder, amount, patch))));
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FluidStack decode(RegistryFriendlyByteBuf buf) {
            int amount = buf.readVarInt();
            if (amount <= 0) {
                return FluidStack.EMPTY;
            }
            Holder<Fluid> holder = FLUID_HOLDER_STREAM_CODEC.decode(buf);
            DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(buf);
            return new FluidStack(holder, amount, patch);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
            if (stack.isEmpty()) {
                buf.writeVarInt(0);
            } else {
                buf.writeVarInt(stack.getAmount());
                FLUID_HOLDER_STREAM_CODEC.encode(buf, stack.typeHolder());
                DataComponentPatch.STREAM_CODEC.encode(buf, stack.getComponentsPatch());
            }
        }
    };

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FluidStack decode(RegistryFriendlyByteBuf buf) {
            FluidStack stack = OPTIONAL_STREAM_CODEC.decode(buf);
            if (stack.isEmpty())
                throw new DecoderException("Empty FluidStack not allowed");
            return stack;
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
            if (stack.isEmpty())
                throw new EncoderException("Empty FluidStack not allowed");
            OPTIONAL_STREAM_CODEC.encode(buf, stack);
        }
    };

    public static final FluidStack EMPTY = new FluidStack();

    private int amount;
    private final @Nullable Holder<Fluid> fluid;
    private final PatchedDataComponentMap components;

    public FluidStack(Fluid fluid, int amount, DataComponentPatch patch) {
        this(fluid.builtInRegistryHolder(), amount, patch);
    }

    public FluidStack(Fluid fluid, int amount) {
        this(fluid, amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Holder<Fluid> fluid, int amount) {
        this(fluid, amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch patch) {
        this(fluid, amount, PatchedDataComponentMap.fromPatch(prototypeOf(fluid), patch));
    }

    private FluidStack(Holder<Fluid> fluid, int amount, PatchedDataComponentMap components) {
        this.fluid = fluid;
        this.amount = amount;
        this.components = components;
    }

    private FluidStack() {
        this.fluid = null;
        this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
    }

    private static DataComponentMap prototypeOf(Holder<Fluid> fluid) {
        return fluid.areComponentsBound() ? fluid.components() : DataComponentMap.EMPTY;
    }

    @Override
    public DataComponentMap getComponents() {
        return isEmpty() ? DataComponentMap.EMPTY : components;
    }

    public DataComponentMap getPrototype() {
        return isEmpty() ? DataComponentMap.EMPTY : prototypeOf(typeHolder());
    }

    public DataComponentPatch getComponentsPatch() {
        return isEmpty() ? DataComponentPatch.EMPTY : components.asPatch();
    }

    public DataComponentMap immutableComponents() {
        return isEmpty() ? DataComponentMap.EMPTY : components.toImmutableMap();
    }

    public boolean hasNonDefault(DataComponentType<?> type) {
        return !isEmpty() && components.hasNonDefault(type);
    }

    public boolean isComponentsPatchEmpty() {
        return isEmpty() || components.asPatch().isEmpty();
    }

    public boolean isEmpty() {
        return this == EMPTY || fluid == null || fluid.value().isSame(Fluids.EMPTY) || amount <= 0;
    }

    public FluidStack split(int amount) {
        int split = Math.min(amount, getAmount());
        FluidStack result = copyWithAmount(split);
        shrink(split);
        return result;
    }

    public FluidStack copyAndClear() {
        if (isEmpty())
            return EMPTY;
        FluidStack copy = copy();
        setAmount(0);
        return copy;
    }

    public Fluid getFluid() {
        return typeHolder().value();
    }

    @Override
    public Holder<Fluid> typeHolder() {
        return isEmpty() ? Fluids.EMPTY.builtInRegistryHolder() : Objects.requireNonNull(fluid);
    }

    public boolean is(Predicate<Holder<Fluid>> predicate) {
        return predicate.test(typeHolder());
    }

    public FluidType getFluidType() {
        return getFluid().getFluidType();
    }

    public boolean is(FluidType fluidType) {
        return getFluidType() == fluidType;
    }

    public FluidStack copy() {
        if (isEmpty())
            return EMPTY;
        return new FluidStack(typeHolder(), amount, components.copy());
    }

    public FluidStack copyWithAmount(int amount) {
        if (isEmpty())
            return EMPTY;
        FluidStack copy = copy();
        copy.setAmount(amount);
        return copy;
    }

    public FluidStack transmuteCopy(Fluid newFluid) {
        return transmuteCopy(newFluid, getAmount());
    }

    public FluidStack transmuteCopy(Fluid newFluid, int newAmount) {
        return isEmpty() ? EMPTY : new FluidStack(newFluid, newAmount, components.asPatch());
    }

    public static boolean matches(FluidStack first, FluidStack second) {
        if (first == second)
            return true;
        return first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
    }

    public static boolean isSameFluid(FluidStack first, FluidStack second) {
        return first.is(second.getFluid());
    }

    public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
        if (!first.is(second.getFluid()))
            return false;
        return first.isEmpty() && second.isEmpty() || Objects.equals(first.components, second.components);
    }

    public static MapCodec<FluidStack> lenientOptionalFieldOf(String fieldName) {
        return CODEC.lenientOptionalFieldOf(fieldName).xmap(optional -> optional.orElse(EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
    }

    public static int hashFluidAndComponents(@Nullable FluidStack stack) {
        if (stack == null)
            return 0;
        int i = 31 + stack.getFluid().hashCode();
        return 31 * i + stack.getComponents().hashCode();
    }

    public String getDescriptionId() {
        return getFluidType().getDescriptionId(this);
    }

    public Component getHoverName() {
        return getFluidType().getDescription(this);
    }

    public <T> @Nullable T set(DataComponentType<T> type, @Nullable T value) {
        return components.set(type, value);
    }

    public <T> @Nullable T set(Supplier<? extends DataComponentType<T>> type, @Nullable T value) {
        return set(type.get(), value);
    }

    public <T> @Nullable T remove(DataComponentType<? extends T> type) {
        return components.remove(type);
    }

    public void applyComponents(DataComponentPatch patch) {
        components.applyPatch(patch);
    }

    public void applyComponents(DataComponentMap map) {
        components.setAll(map);
    }

    public int amount() {
        return isEmpty() ? 0 : amount;
    }

    public int getAmount() {
        return amount();
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void limitSize(int amount) {
        if (!isEmpty() && getAmount() > amount)
            setAmount(amount);
    }

    public void grow(int added) {
        setAmount(getAmount() + added);
    }

    public void shrink(int removed) {
        grow(-removed);
    }

    @Override
    public String toString() {
        return getAmount() + " " + getFluid();
    }
}
