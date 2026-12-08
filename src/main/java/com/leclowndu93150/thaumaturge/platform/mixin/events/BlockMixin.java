package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.events.BlockDropCapture;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures block drops and fires BlockDropsEvent in place of vanilla's direct spawning (NeoForge Block patch). */
@Mixin(Block.class)
abstract class BlockMixin {
    private static final String DROP_1 = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V";
    private static final String DROP_2 = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V";
    private static final String DROP_3 = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V";
    private static final String SPAWN_AFTER_BREAK = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Z)V";

    @Inject(method = {DROP_1,
            DROP_2}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)Ljava/util/List;"))
    private static void thaumaturge$beginCapture4(CallbackInfo ci) {
        BlockDropCapture.begin();
    }

    @Inject(method = DROP_3, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;"))
    private static void thaumaturge$beginCapture6(CallbackInfo ci) {
        BlockDropCapture.begin();
    }

    @WrapOperation(method = DROP_1, at = @At(value = "INVOKE", target = SPAWN_AFTER_BREAK))
    private static void thaumaturge$blockDrops1(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropXp, Operation<Void> original) {
        CommonHooks.handleBlockDrops(level, pos, state, null, BlockDropCapture.stop(), null, tool);
    }

    @WrapOperation(method = DROP_2, at = @At(value = "INVOKE", target = SPAWN_AFTER_BREAK))
    private static void thaumaturge$blockDrops2(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropXp, Operation<Void> original, @Local(argsOnly = true) @Nullable BlockEntity blockEntity) {
        CommonHooks.handleBlockDrops(level, pos, state, blockEntity, BlockDropCapture.stop(), null, tool);
    }

    @WrapOperation(method = DROP_3, at = @At(value = "INVOKE", target = SPAWN_AFTER_BREAK))
    private static void thaumaturge$blockDrops3(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropXp, Operation<Void> original, @Local(argsOnly = true) @Nullable BlockEntity blockEntity, @Local(argsOnly = true) @Nullable Entity breaker) {
        CommonHooks.handleBlockDrops(level, pos, state, blockEntity, BlockDropCapture.stop(), breaker, tool);
    }

    @WrapOperation(method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean thaumaturge$captureDrop(Level level, Entity entity, Operation<Boolean> original) {
        return BlockDropCapture.tryCapture(entity) || original.call(level, entity);
    }
}
