package com.leclowndu93150.thaumaturge.client.effect;

import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

/**
 * World-space geometry that must draw late (after translucent terrain). Renderers enqueue draws while they submit;
 * the queue is flushed into the frame's submit collector during level submit collection ({@link WorldRenderHooks}),
 * with each draw's pose stack translated to its origin relative to the camera. Draws submit through
 * {@link TTWorldSubmits#afterTerrain}.
 */
public final class LateWorldRenderQueue {
    public interface LateDraw {
        void draw(PoseStack poseStack, OrderedSubmitNodeCollector collector);
    }

    private record Entry(Vec3 origin, LateDraw draw) {
    }

    private static final List<Entry> QUEUE = new ArrayList<>();

    private LateWorldRenderQueue() {}

    public static void clear() {
        QUEUE.clear();
    }

    public static void enqueue(Vec3 origin, LateDraw draw) {
        QUEUE.add(new Entry(origin, draw));
    }

    /**
     * Submits geometry drawn with one of the mod's own shaders. 26.1 deferred these past the level when an Iris shader
     * pack was active; on 26.3 they go through the feature system like everything else, except during Iris' shadow pass.
     */
    public static void submitOwnShader(PoseStack poseStack, SubmitNodeCollector collector, RenderType type, SubmitNodeCollector.CustomGeometryRenderer renderer) {
        if (!IrisCompat.isShadowPass()) {
            collector.submitCustomGeometry(poseStack, type, renderer);
        }
    }

    static void submit(LevelRenderContext context) {
        if (QUEUE.isEmpty()) {
            return;
        }
        Vec3 cam = context.levelState().cameraRenderState.pos;
        PoseStack poseStack = context.poseStack();
        OrderedSubmitNodeCollector collector = context.submitNodeCollector();
        for (Entry entry : QUEUE) {
            poseStack.pushPose();
            poseStack.translate(entry.origin.x - cam.x, entry.origin.y - cam.y, entry.origin.z - cam.z);
            entry.draw.draw(poseStack, collector);
            poseStack.popPose();
        }
        QUEUE.clear();
    }
}
