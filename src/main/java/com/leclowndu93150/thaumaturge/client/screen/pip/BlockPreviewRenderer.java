package com.leclowndu93150.thaumaturge.client.screen.pip;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.DynamicBlockStateModel;

public class BlockPreviewRenderer extends PictureInPictureRenderer<BlockPreviewRenderState> {

    private static final ChunkSectionLayer[] LAYERS = ChunkSectionLayer.values();

    public BlockPreviewRenderer() {}

    @Override
    public Class<BlockPreviewRenderState> getRenderStateClass() {
        return BlockPreviewRenderState.class;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected void renderToTexture(BlockPreviewRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {

        if (state.blocks().isEmpty())
            return;
        float scale = state.zoom() * state.previewScale();
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-state.centerX(), -state.centerY(), 0);
        poseStack.rotate(Axis.XP.rotationDegrees(180));
        poseStack.rotate(Axis.XP.rotationDegrees(state.rotX()));
        poseStack.rotate(Axis.YP.rotationDegrees(state.rotY()));

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : state.blocks().keySet()) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        float mbCenterX = (minX + maxX + 1) / 2.0F;
        float mbCenterY = (minY + maxY + 1) / 2.0F;
        float mbCenterZ = (minZ + maxZ + 1) / 2.0F;
        poseStack.translate(-mbCenterX, -mbCenterY, -mbCenterZ);

        Map<BlockPos, BlockState> visible = new HashMap<>();
        for (var entry : state.blocks().entrySet()) {
            if (state.visibleLayer() < 0 || entry.getKey().getY() <= minY + state.visibleLayer())
                visible.put(entry.getKey(), entry.getValue());
        }
        PreviewBlockGetter blockGetter = new PreviewBlockGetter(visible);
        FluidRenderer fluids = new FluidRenderer(Minecraft.getInstance().getModelManager().getFluidStateModelSet());
        RandomSource random = RandomSource.create();
        BlockStateModelSet modelSet = Minecraft.getInstance().getModelManager().getBlockStateModelSet();

        for (Map.Entry<BlockPos, BlockState> block : visible.entrySet()) {
            BlockPos blockPos = block.getKey();
            BlockState bs = block.getValue();
            BlockStateModel model = modelSet.get(bs);
            poseStack.pushPose();
            poseStack.translate(blockPos.getX(), blockPos.getY(), blockPos.getZ());

            if (!bs.getFluidState().isEmpty()) {
                for (ChunkSectionLayer target : LAYERS) {
                    collector.submitCustomGeometry(poseStack, getRenderTypeForLayer(target), (pose, buffer) -> fluids.tesselate(blockGetter, blockPos,
                            layer -> layer == target ? new PreviewFluidVertexConsumer(buffer, pose, blockPos) : DiscardingVertexConsumer.INSTANCE, bs, bs.getFluidState()));
                }
            }
            random.setSeed(42L);
            List<BlockStateModelPart> parts = new ArrayList<>();
            if (model instanceof DynamicBlockStateModel dynamic) {
                dynamic.collectParts(blockGetter, blockPos, bs, random, parts);
            } else {
                model.collectParts(random, parts);
            }

            Map<ChunkSectionLayer, List<BakedQuad>> quads = new EnumMap<>(ChunkSectionLayer.class);
            for (BlockStateModelPart part : parts) {
                collectVisibleQuads(bs, part, blockGetter, blockPos, quads);
            }
            quads.forEach((layer, layerQuads) -> collector.submitCustomGeometry(poseStack, getRenderTypeForLayer(layer), (pose, buffer) -> {
                QuadInstance quadInstance = new QuadInstance();
                for (BakedQuad quad : layerQuads) {
                    quadInstance.setColor(-1);
                    quadInstance.setLightCoords(15728880);
                    buffer.putBakedQuad(pose, quad, quadInstance);
                }
            }));

            poseStack.popPose();
        }
    }

    private static void collectVisibleQuads(BlockState state, BlockStateModelPart part, PreviewBlockGetter blockGetter, BlockPos pos, Map<ChunkSectionLayer, List<BakedQuad>> out) {
        for (Direction direction : Direction.values()) {
            BlockPos adjacentPos = pos.relative(direction);
            BlockState adjacentState = blockGetter.getBlockState(adjacentPos);

            if (state.skipRendering(adjacentState, direction)) {
                continue;
            }

            for (BakedQuad quad : part.getQuads(direction)) {
                out.computeIfAbsent(quad.materialInfo().layer(), layer -> new ArrayList<>()).add(quad);
            }
        }

        for (BakedQuad quad : part.getQuads(null)) {
            out.computeIfAbsent(quad.materialInfo().layer(), layer -> new ArrayList<>()).add(quad);
        }
    }

    private static RenderType getRenderTypeForLayer(ChunkSectionLayer layer) {
        return switch (layer) {
            case SOLID -> RenderTypes.solidMovingBlock();
            case CUTOUT -> RenderTypes.cutoutMovingBlock();
            case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
        };
    }

    @Override
    protected String getTextureLabel() {
        return "Thaumaturge multiblock preview";
    }
}
