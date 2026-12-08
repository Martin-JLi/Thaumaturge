package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import org.jspecify.annotations.Nullable;

/**
 * Subset of NeoForge's {@code IBlockExtension}, injected into {@link Block}.
 * Overridable hooks are wired to their vanilla call sites by mixins in {@code platform.mixin.extensions}.
 */
public interface IBlockExtension {
    private Block self() {
        return (Block) this;
    }

    /** Level-sensitive explosion resistance; used by {@link net.minecraft.world.level.ExplosionDamageCalculator}. */
    default float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return self().getExplosionResistance();
    }

    /**
     * Experience dropped when the block is broken. Vanilla experience-dropping blocks override this like NeoForge's
     * patches do; the value is consumed by {@code BlockDropsEvent} (events layer).
     */
    default int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool) {
        return 0;
    }

    /** Enchanting power this block provides to a nearby enchanting table. */
    default float getEnchantPowerBonus(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER) ? 1 : 0;
    }

    /** Called when a neighbouring block entity changes (comparator output update). */
    default void onNeighborChange(BlockState state, LevelReader level, BlockPos pos, BlockPos neighbor) {}

    /** Location- and entity-sensitive sound type. */
    default SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return state.getSoundType();
    }

    /** Whether the given entity (dragon, wither, mobs breaking blocks) may destroy this block. */
    default boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        if (entity instanceof EnderDragon) {
            return !self().defaultBlockState().is(BlockTags.DRAGON_IMMUNE);
        } else if (entity instanceof WitherBoss || entity instanceof WitherSkull) {
            return state.isAir() || WitherBoss.canDestroy(state);
        }
        return true;
    }

    /** State-sensitive piston push reaction; {@code null} falls back to the block properties. */
    default @Nullable PushReaction getPistonPushReaction(BlockState state) {
        return null;
    }
}
