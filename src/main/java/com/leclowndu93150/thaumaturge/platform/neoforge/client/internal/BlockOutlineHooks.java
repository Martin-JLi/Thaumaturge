package com.leclowndu93150.thaumaturge.platform.neoforge.client.internal;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.CustomBlockOutlineRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.jetbrains.annotations.ApiStatus;

/**
 * Carries the custom outline renderers of the current frame from extraction to submission. NeoForge stores them on
 * {@code BlockOutlineRenderState}; both phases run on the render thread, so a field is sufficient here.
 */
@ApiStatus.Internal
public final class BlockOutlineHooks {
    private static List<CustomBlockOutlineRenderer> renderers = List.of();

    private BlockOutlineHooks() {}

    public static void clear() {
        renderers = List.of();
    }

    public static void set(List<CustomBlockOutlineRenderer> list) {
        renderers = List.copyOf(list);
    }

    /** Runs the custom renderers; returns {@code true} if the vanilla outline must be skipped. */
    public static boolean render(BlockOutlineRenderState state, SubmitNodeCollector collector, PoseStack poseStack, LevelRenderState levelRenderState) {
        boolean cancel = false;
        for (CustomBlockOutlineRenderer renderer : renderers) {
            cancel |= renderer.render(state, collector, poseStack, levelRenderState);
        }
        return cancel;
    }
}
