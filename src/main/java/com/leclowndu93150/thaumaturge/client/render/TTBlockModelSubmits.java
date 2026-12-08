package com.leclowndu93150.thaumaturge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.DynamicBlockStateModel;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Replacement for NeoForge's {@code submitMultiLayerBlockModel}: submits block model parts with each quad drawn in the
 * item sheet matching its chunk layer, through Fabric's layer-aware {@code submitBlockModel}.
 */
public final class TTBlockModelSubmits {
    private TTBlockModelSubmits() {}

    public static void submitMultiLayer(OrderedSubmitNodeCollector collector, PoseStack poseStack, List<BlockStateModelPart> parts, boolean translucent, int[] tints, int light, int overlay, int outline) {
        collector.submitBlockModel(poseStack, TTBlockModelSubmits::sheet, translucent, parts, null, tints, light, overlay, outline);
    }

    /** Collects parts with level context when the model is level-aware (NeoForge-style dynamic model), plainly otherwise. */
    public static void collectParts(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        if (model instanceof DynamicBlockStateModel dynamic) {
            dynamic.collectParts(level, pos, state, random, output);
        } else {
            model.collectParts(random, output);
        }
    }

    private static RenderType sheet(ChunkSectionLayer layer) {
        return layer == ChunkSectionLayer.TRANSLUCENT ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockItemSheet();
    }
}
