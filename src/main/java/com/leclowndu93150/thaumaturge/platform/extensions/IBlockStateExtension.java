package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Subset of NeoForge's {@code IBlockStateExtension}, injected into {@link BlockState}. */
public interface IBlockStateExtension {
    private BlockState self() {
        return (BlockState) this;
    }

    default float getExplosionResistance(BlockGetter level, BlockPos pos, Explosion explosion) {
        return self().getBlock().getExplosionResistance(self(), level, pos, explosion);
    }

    default int getExpDrop(LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool) {
        return self().getBlock().getExpDrop(self(), level, pos, blockEntity, breaker, tool);
    }

    default float getEnchantPowerBonus(LevelReader level, BlockPos pos) {
        return self().getBlock().getEnchantPowerBonus(self(), level, pos);
    }

    default void onNeighborChange(LevelReader level, BlockPos pos, BlockPos neighbor) {
        self().getBlock().onNeighborChange(self(), level, pos, neighbor);
    }

    default SoundType getSoundType(LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return self().getBlock().getSoundType(self(), level, pos, entity);
    }

    default boolean canEntityDestroy(BlockGetter level, BlockPos pos, Entity entity) {
        return self().getBlock().canEntityDestroy(self(), level, pos, entity);
    }
}
