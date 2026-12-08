package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.internal.FreshBlockEntityTracker;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Shadow
    @Final
    private Level level;

    /** NeoForge: queue block entities added to a loaded chunk for {@code onLoad()}. */
    @Inject(method = "addAndRegisterBlockEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk;updateBlockEntityTicker(Lnet/minecraft/world/level/block/entity/BlockEntity;)V", shift = At.Shift.AFTER))
    private void thaumaturge$queueOnLoad(BlockEntity blockEntity, CallbackInfo ci) {
        ((FreshBlockEntityTracker) this.level).thaumaturge$addFreshBlockEntities(List.of(blockEntity));
    }

    /** NeoForge: queue all block entities of a chunk that finished loading for {@code onLoad()}. */
    @Inject(method = "registerAllBlockEntitiesAfterLevelLoad", at = @At("HEAD"))
    private void thaumaturge$queueOnLoadAll(CallbackInfo ci) {
        ((FreshBlockEntityTracker) this.level).thaumaturge$addFreshBlockEntities(((LevelChunk) (Object) this).getBlockEntities().values());
    }

    /** NeoForge: notify block entities of their chunk being unloaded. */
    @Inject(method = "clearAllBlockEntities", at = @At("HEAD"))
    private void thaumaturge$onChunkUnloaded(CallbackInfo ci) {
        Map<BlockPos, BlockEntity> blockEntities = ((LevelChunk) (Object) this).getBlockEntities();
        blockEntities.values().forEach(BlockEntity::onChunkUnloaded);
    }
}
