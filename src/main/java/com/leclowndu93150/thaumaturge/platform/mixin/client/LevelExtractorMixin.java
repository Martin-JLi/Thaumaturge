package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.BlockOutlineHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires the cancellable {@link ExtractBlockOutlineRenderStateEvent} before the block outline shape is extracted. */
@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
    @Shadow
    private @Nullable ClientLevel level;

    /** NeoForge frustum-culls block entity renderers by {@code IBlockEntityRendererExtension#getRenderBoundingBox}. */
    @WrapOperation(method = "extractVisibleBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;"))
    private @Nullable BlockEntityRenderState thaumaturge$cullBlockEntity(BlockEntityRenderDispatcher dispatcher, BlockEntity blockEntity, float partialTicks, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress, boolean globallyRendered, Operation<BlockEntityRenderState> original, @Local(argsOnly = true) Camera camera) {
        BlockEntityRenderer<BlockEntity, ?> renderer = dispatcher.getRenderer(blockEntity);
        if (renderer != null && blockEntity.hasLevel() && !camera.getCullFrustum().isVisible(renderer.getRenderBoundingBox(blockEntity))) {
            return null;
        }
        return original.call(dispatcher, blockEntity, partialTicks, breakProgress, globallyRendered);
    }

    @Inject(method = "extractBlockOutline", at = @At("HEAD"))
    private void thaumaturge$clearCustomOutlines(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci) {
        BlockOutlineHooks.clear();
    }

    @Inject(method = "extractBlockOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;", ordinal = 0), cancellable = true)
    private void thaumaturge$extractBlockOutline(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci, @Local BlockHitResult blockHitResult, @Local BlockPos pos, @Local BlockState state, @Local(ordinal = 0) boolean isBlockTranslucent, @Local(ordinal = 1) boolean highContrast, @Local CollisionContext context) {
        var event = new ExtractBlockOutlineRenderStateEvent((LevelExtractor) (Object) this, this.level, pos, state, blockHitResult, context, isBlockTranslucent, highContrast, camera,
                levelRenderState);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            ci.cancel();
            return;
        }
        BlockOutlineHooks.set(event.getCustomRenderers());
    }
}
