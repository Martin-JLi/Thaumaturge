package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    /**
     * NeoForge {@code CommonHooks.canEntityDestroy}: the block's {@code canEntityDestroy} is consulted next to the
     * DRAGON_IMMUNE check (the mob-griefing event half belongs to the events layer).
     */
    @WrapOperation(method = "checkWalls", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean thaumaturge$canEntityDestroy(BlockState state, TagKey<Block> tag, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level, @Local(name = "blockPos") BlockPos pos) {
        boolean result = original.call(state, tag);
        if (tag == BlockTags.DRAGON_IMMUNE) {
            return result || !state.canEntityDestroy(level, pos, (EnderDragon) (Object) this);
        }
        return result;
    }
}
