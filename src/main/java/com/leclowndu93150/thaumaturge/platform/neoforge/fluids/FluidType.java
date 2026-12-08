package com.leclowndu93150.thaumaturge.platform.neoforge.fluids;

import com.google.common.collect.ImmutableMap;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.SoundAction;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.SoundActions;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.NeoForgeRegistries;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Util;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge fluid type: shared properties and behaviour of a group of fluids (usually the source and flowing variant).
 * Registered in {@link NeoForgeRegistries#FLUID_TYPES}; a fluid's type is obtained through the injected
 * {@code Fluid#getFluidType()} (see {@link IFluidTypeHolder}).
 *
 * <p>On Fabric, the entity behaviour accessors are honoured where Thaumaturge relies on them (see
 * {@code platform.mixin.transfer} fluid mixins); see the porting report for which ones.
 */
public class FluidType {
    public static final int BUCKET_VOLUME = 1000;

    private @Nullable String descriptionId;
    private final double motionScale;
    private final boolean canPushEntity;
    private final boolean canSwim;
    private final boolean canDrown;
    private final float fallDistanceModifier;
    private final boolean canExtinguish;
    private final boolean canConvertToSource;
    private final boolean supportsBoating;
    private final @Nullable PathType pathType;
    private final @Nullable PathType adjacentPathType;
    private final boolean canHydrate;
    private final int lightLevel;
    private final int density;
    private final int temperature;
    private final int viscosity;
    private final Rarity rarity;
    private final @Nullable DripstoneDripInfo dripInfo;
    private final boolean isWaterLike;
    protected final Map<SoundAction, SoundEvent> sounds;

    public FluidType(final Properties properties) {
        this.descriptionId = properties.descriptionId;
        this.motionScale = properties.motionScale;
        this.canPushEntity = properties.canPushEntity;
        this.canSwim = properties.canSwim;
        this.canDrown = properties.canDrown;
        this.fallDistanceModifier = properties.fallDistanceModifier;
        this.canExtinguish = properties.canExtinguish;
        this.canConvertToSource = properties.canConvertToSource;
        this.supportsBoating = properties.supportsBoating;
        this.pathType = properties.pathType;
        this.adjacentPathType = properties.adjacentPathType;
        this.sounds = ImmutableMap.copyOf(properties.sounds);
        this.canHydrate = properties.canHydrate;
        this.lightLevel = properties.lightLevel;
        this.density = properties.density;
        this.temperature = properties.temperature;
        this.viscosity = properties.viscosity;
        this.rarity = properties.rarity;
        this.dripInfo = properties.dripInfo;
        this.isWaterLike = properties.isWaterLike;
    }

    /* Default accessors */

    public Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    public String getDescriptionId() {
        if (descriptionId == null) {
            descriptionId = Util.makeDescriptionId("fluid_type", NeoForgeRegistries.FLUID_TYPES.getKey(this));
        }
        return descriptionId;
    }

    public int getLightLevel() {
        return lightLevel;
    }

    public int getDensity() {
        return density;
    }

    public int getTemperature() {
        return temperature;
    }

    public int getViscosity() {
        return viscosity;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public @Nullable DripstoneDripInfo getDripInfo() {
        return dripInfo;
    }

    public @Nullable SoundEvent getSound(SoundAction action) {
        return sounds.get(action);
    }

    /* Entity-based accessors */

    public double motionScale(Entity entity) {
        return motionScale;
    }

    public boolean canPushEntity(Entity entity) {
        return canPushEntity;
    }

    public boolean canSwim(Entity entity) {
        return canSwim;
    }

    public float getFallDistanceModifier(Entity entity) {
        return fallDistanceModifier;
    }

    public boolean canExtinguish(Entity entity) {
        return canExtinguish;
    }

    /**
     * Handles the movement of a living entity in this fluid.
     *
     * @return {@code true} if the movement was handled and the default fluid movement must be skipped
     */
    public boolean move(LivingEntity entity, Vec3 movementVector, double gravity) {
        return false;
    }

    public boolean canDrownIn(LivingEntity entity) {
        return canDrown;
    }

    public boolean supportsBoating(AbstractBoat boat) {
        return supportsBoating;
    }

    public boolean supportsBoating(FluidState state, AbstractBoat boat) {
        return supportsBoating(boat);
    }

    public boolean canRideVehicleUnder(Entity vehicle, Entity rider) {
        if (this == VanillaFluidTypes.WATER)
            return !vehicle.dismountsUnderwater();
        return true;
    }

    public boolean canHydrate(Entity entity) {
        return canHydrate;
    }

    public @Nullable SoundEvent getSound(Entity entity, SoundAction action) {
        return getSound(action);
    }

    /* Level-based accessors */

    public boolean canExtinguish(FluidState state, BlockGetter getter, BlockPos pos) {
        return canExtinguish;
    }

    public boolean canConvertToSource(FluidState state, LevelReader reader, BlockPos pos) {
        return canConvertToSource;
    }

    public @Nullable PathType getBlockPathType(FluidState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, boolean canFluidLog) {
        return pathType;
    }

    public @Nullable PathType getAdjacentBlockPathType(FluidState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
        return adjacentPathType;
    }

    public @Nullable SoundEvent getSound(@Nullable LivingEntity entity, BlockGetter getter, BlockPos pos, SoundAction action) {
        return getSound(action);
    }

    public boolean canHydrate(FluidState state, BlockGetter getter, BlockState source, BlockPos sourcePos) {
        return canHydrate;
    }

    public int getLightLevel(FluidState state, BlockAndLightGetter getter, BlockPos pos) {
        return getLightLevel();
    }

    public int getDensity(FluidState state, BlockAndLightGetter getter, BlockPos pos) {
        return getDensity();
    }

    public int getTemperature(FluidState state, BlockAndLightGetter getter, BlockPos pos) {
        return getTemperature();
    }

    public int getViscosity(FluidState state, BlockAndLightGetter getter, BlockPos pos) {
        return getViscosity();
    }

    public boolean getIsWaterLike() {
        return isWaterLike;
    }

    /* Stack-based accessors */

    public boolean canConvertToSource(FluidStack stack) {
        return canConvertToSource;
    }

    public @Nullable SoundEvent getSound(FluidStack stack, SoundAction action) {
        return getSound(action);
    }

    public Component getDescription(FluidStack stack) {
        return Component.translatable(getDescriptionId(stack));
    }

    public String getDescriptionId(FluidStack stack) {
        return getDescriptionId();
    }

    public boolean canHydrate(FluidStack stack) {
        return canHydrate;
    }

    public int getLightLevel(FluidStack stack) {
        return getLightLevel();
    }

    public int getDensity(FluidStack stack) {
        return getDensity();
    }

    public int getTemperature(FluidStack stack) {
        return getTemperature();
    }

    public int getViscosity(FluidStack stack) {
        return getViscosity();
    }

    public Rarity getRarity(FluidStack stack) {
        return getRarity();
    }

    /* Helpers */

    public final boolean isAir() {
        return this == VanillaFluidTypes.EMPTY;
    }

    public final boolean isVanilla() {
        return this == VanillaFluidTypes.LAVA || this == VanillaFluidTypes.WATER;
    }

    public ItemStack getBucket(FluidStack stack) {
        return new ItemStack(stack.getFluid().getBucket());
    }

    public BlockState getBlockForFluidState(BlockAndLightGetter getter, BlockPos pos, FluidState state) {
        return state.createLegacyBlock();
    }

    public FluidState getStateForPlacement(BlockAndLightGetter getter, BlockPos pos, FluidStack stack) {
        return stack.getFluid().defaultFluidState();
    }

    public final boolean canBePlacedInLevel(BlockAndLightGetter getter, BlockPos pos, FluidState state) {
        return !getBlockForFluidState(getter, pos, state).isAir();
    }

    public final boolean canBePlacedInLevel(BlockAndLightGetter getter, BlockPos pos, FluidStack stack) {
        return canBePlacedInLevel(getter, pos, getStateForPlacement(getter, pos, stack));
    }

    public final boolean isLighterThanAir() {
        return getDensity() <= 0;
    }

    public boolean isVaporizedOnPlacement(Level level, BlockPos pos, FluidStack stack) {
        if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
            return this == VanillaFluidTypes.WATER || getStateForPlacement(level, pos, stack).is(FluidTags.WATER);
        }
        return false;
    }

    public void onVaporize(@Nullable LivingEntity entity, Level level, BlockPos pos, FluidStack stack) {
        SoundEvent sound = getSound(entity, level, pos, SoundActions.FLUID_VAPORIZE);
        level.playSound(entity, pos, sound != null ? sound : SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX(), pos.getY(), pos.getZ(), 8, 1.0, 1.0, 1.0, 0.0, ClientboundLevelParticlesPacket.RandomizationType.ALTERNATIVE);
        }
    }

    @Override
    public String toString() {
        @Nullable
        Identifier name = NeoForgeRegistries.FLUID_TYPES.getKey(this);
        return name != null ? name.toString() : "Unregistered FluidType";
    }

    public static final class Properties {
        private @Nullable String descriptionId;
        private double motionScale = 0.014D;
        private boolean canPushEntity = true;
        private boolean canSwim = true;
        private boolean canDrown = true;
        private float fallDistanceModifier = 0.5F;
        private boolean canExtinguish = false;
        private boolean canConvertToSource = false;
        private boolean supportsBoating = false;
        private @Nullable PathType pathType = PathType.WATER;
        private @Nullable PathType adjacentPathType = PathType.WATER_BORDER;
        private final Map<SoundAction, SoundEvent> sounds = new HashMap<>();
        private boolean canHydrate = false;
        private int lightLevel = 0;
        private int density = 1000;
        private int temperature = 300;
        private int viscosity = 1000;
        private Rarity rarity = Rarity.COMMON;
        private @Nullable DripstoneDripInfo dripInfo;
        private boolean isWaterLike = false;

        private Properties() {}

        public static Properties create() {
            return new Properties();
        }

        public Properties descriptionId(String descriptionId) {
            this.descriptionId = descriptionId;
            return this;
        }

        public Properties motionScale(double motionScale) {
            this.motionScale = motionScale;
            return this;
        }

        public Properties canPushEntity(boolean canPushEntity) {
            this.canPushEntity = canPushEntity;
            return this;
        }

        public Properties canSwim(boolean canSwim) {
            this.canSwim = canSwim;
            return this;
        }

        public Properties canDrown(boolean canDrown) {
            this.canDrown = canDrown;
            return this;
        }

        public Properties fallDistanceModifier(float fallDistanceModifier) {
            this.fallDistanceModifier = fallDistanceModifier;
            return this;
        }

        public Properties canExtinguish(boolean canExtinguish) {
            this.canExtinguish = canExtinguish;
            return this;
        }

        public Properties canConvertToSource(boolean canConvertToSource) {
            this.canConvertToSource = canConvertToSource;
            return this;
        }

        public Properties supportsBoating(boolean supportsBoating) {
            this.supportsBoating = supportsBoating;
            return this;
        }

        public Properties pathType(@Nullable PathType pathType) {
            this.pathType = pathType;
            return this;
        }

        public Properties adjacentPathType(@Nullable PathType adjacentPathType) {
            this.adjacentPathType = adjacentPathType;
            return this;
        }

        public Properties sound(SoundAction action, SoundEvent sound) {
            this.sounds.put(action, sound);
            return this;
        }

        public Properties canHydrate(boolean canHydrate) {
            this.canHydrate = canHydrate;
            return this;
        }

        public Properties lightLevel(int lightLevel) {
            if (lightLevel < 0 || lightLevel > 15)
                throw new IllegalArgumentException("The light level should be between [0,15].");
            this.lightLevel = lightLevel;
            return this;
        }

        public Properties density(int density) {
            this.density = density;
            return this;
        }

        public Properties temperature(int temperature) {
            this.temperature = temperature;
            return this;
        }

        public Properties viscosity(int viscosity) {
            if (viscosity < 0)
                throw new IllegalArgumentException("The viscosity should never be negative.");
            this.viscosity = viscosity;
            return this;
        }

        public Properties rarity(Rarity rarity) {
            this.rarity = rarity;
            return this;
        }

        public Properties addDripstoneDripping(float chance, ParticleOptions dripParticle, Block cauldron, @Nullable SoundEvent fillSound) {
            if (fillSound != null) {
                this.sounds.put(SoundActions.CAULDRON_DRIP, fillSound);
            }
            this.dripInfo = new DripstoneDripInfo(chance, dripParticle, cauldron);
            return this;
        }

        public Properties isWaterLike(boolean isWaterLike) {
            this.isWaterLike = isWaterLike;
            return this;
        }
    }

    public record DripstoneDripInfo(float chance, @Nullable ParticleOptions dripParticle, Block filledCauldron) {
    }
}
