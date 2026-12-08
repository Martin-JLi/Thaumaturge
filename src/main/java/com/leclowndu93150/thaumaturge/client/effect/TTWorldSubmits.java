package com.leclowndu93150.thaumaturge.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Helpers for world-space geometry that 26.1 drew straight into the buffer source after weather. 26.3 only renders
 * through the feature system, so such geometry is submitted to the {@code afterTerrain} phase, which runs after
 * translucent terrain (the closest phase to the old "after weather" draw).
 */
public final class TTWorldSubmits {
    private TTWorldSubmits() {}

    /** Submits custom geometry drawn after translucent terrain, with the current pose of {@code poseStack}. */
    public static void afterTerrain(OrderedSubmitNodeCollector collector, PoseStack poseStack, RenderType type, SubmitNodeCollector.CustomGeometryRenderer renderer) {
        collector.submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new CustomFeatureRenderer.Submit(poseStack.last().copy(), type, renderer));
    }

    /**
     * Submits geometry drawn after translucent terrain whose vertices are written in camera-relative world space by
     * {@code drawer} (the pose argument is identity).
     */
    public static void afterTerrain(OrderedSubmitNodeCollector collector, RenderType type, SubmitNodeCollector.CustomGeometryRenderer drawer) {
        collector.submitCustom(SubmitRenderPhases.AFTER_TERRAIN, new CustomFeatureRenderer.Submit(new PoseStack().last(), type, drawer));
    }
}
