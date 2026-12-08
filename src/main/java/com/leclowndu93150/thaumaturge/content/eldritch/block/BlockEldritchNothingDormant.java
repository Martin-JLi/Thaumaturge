package com.leclowndu93150.thaumaturge.content.eldritch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

public final class BlockEldritchNothingDormant extends Block {
    public BlockEldritchNothingDormant(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide() && !EldritchVoidContact.isEnclosed(level, pos)) {
            level.setBlock(pos, EldritchVoidContact.exposedState(), Block.UPDATE_ALL);
        }
    }
}
