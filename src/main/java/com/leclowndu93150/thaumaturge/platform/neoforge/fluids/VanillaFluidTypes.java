package com.leclowndu93150.thaumaturge.platform.neoforge.fluids;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.SoundActions;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.NeoForgeRegistries;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;

/**
 * The fluid types NeoForge defines for vanilla fluids ({@code NeoForgeMod.EMPTY_TYPE/WATER_TYPE/LAVA_TYPE}), plus
 * on-demand types for fluids from other Fabric mods, derived from Fabric's {@link FluidVariantAttributes}.
 */
public final class VanillaFluidTypes {
    public static final FluidType EMPTY = new FluidType(FluidType.Properties.create().descriptionId("block.minecraft.air").motionScale(1D).canPushEntity(false).canSwim(false).canDrown(false)
            .fallDistanceModifier(1F).pathType(null).adjacentPathType(null).density(0).temperature(0).viscosity(0));

    public static final FluidType WATER = new FluidType(FluidType.Properties.create().descriptionId("block.minecraft.water").fallDistanceModifier(0F).canExtinguish(true).canConvertToSource(true)
            .supportsBoating(true).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
            .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH).canHydrate(true).isWaterLike(true));

    public static final FluidType LAVA = new FluidType(FluidType.Properties.create().descriptionId("block.minecraft.lava").canSwim(false).canDrown(false).pathType(PathType.LAVA).adjacentPathType(null)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA).lightLevel(15).density(3000).viscosity(6000)
            .temperature(1300).motionScale(0.0023333333333333335D));

    private static final Map<Fluid, FluidType> FOREIGN = new ConcurrentHashMap<>();
    private static boolean registered;

    private VanillaFluidTypes() {}

    /** Registers the vanilla types in {@link NeoForgeRegistries#FLUID_TYPES}; must run before registries freeze. */
    public static synchronized void register() {
        if (registered)
            return;
        registered = true;
        Registry.register(NeoForgeRegistries.FLUID_TYPES, Identifier.withDefaultNamespace("empty"), EMPTY);
        Registry.register(NeoForgeRegistries.FLUID_TYPES, Identifier.withDefaultNamespace("water"), WATER);
        Registry.register(NeoForgeRegistries.FLUID_TYPES, Identifier.withDefaultNamespace("lava"), LAVA);
    }

    /** Default {@code Fluid#getFluidType()} for fluids that do not override it. */
    public static FluidType forFluid(Fluid fluid) {
        if (fluid == Fluids.EMPTY)
            return EMPTY;
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER)
            return WATER;
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA)
            return LAVA;
        return FOREIGN.computeIfAbsent(fluid, VanillaFluidTypes::fromFabricAttributes);
    }

    private static FluidType fromFabricAttributes(Fluid fluid) {
        FluidVariant variant = FluidVariant.of(fluid);
        FluidType.Properties properties = FluidType.Properties.create().descriptionId(fluid.defaultFluidState().createLegacyBlock().getBlock().getDescriptionId())
                .lightLevel(Math.clamp(FluidVariantAttributes.getLuminance(variant), 0, 15)).temperature(FluidVariantAttributes.getTemperature(variant))
                .viscosity(Math.max(0, FluidVariantAttributes.getViscosity(variant, null))).density(FluidVariantAttributes.isLighterThanAir(variant) ? -1000 : 1000)
                .sound(SoundActions.BUCKET_FILL, FluidVariantAttributes.getFillSound(variant)).sound(SoundActions.BUCKET_EMPTY, FluidVariantAttributes.getEmptySound(variant)).rarity(Rarity.COMMON);
        return new FluidType(properties) {
            @Override
            public Component getDescription() {
                return FluidVariantAttributes.getName(variant);
            }
        };
    }
}
