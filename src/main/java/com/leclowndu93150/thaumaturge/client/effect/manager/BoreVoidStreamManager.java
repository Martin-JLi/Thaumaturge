package com.leclowndu93150.thaumaturge.client.effect.manager;

import com.leclowndu93150.thaumaturge.client.effect.geometry.PolyCone;
import com.leclowndu93150.thaumaturge.client.effect.instance.BoreStreamInstance;
import com.leclowndu93150.thaumaturge.client.effect.instance.StreamInstance;
import com.leclowndu93150.thaumaturge.client.effect.instance.VoidStreamInstance;
import com.leclowndu93150.thaumaturge.client.effect.rendertype.EssentiaStreamRenderType;
import com.leclowndu93150.thaumaturge.client.effect.rendertype.VoidStreamRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.leclowndu93150.thaumaturge.client.effect.TTWorldSubmits;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;

public final class BoreVoidStreamManager extends AbstractFXManager<IFXInstance> {
    public static final BoreVoidStreamManager INSTANCE = new BoreVoidStreamManager();

    private static final float TWO_PI = Mth.TWO_PI;
    private static final float HALF_PI = Mth.HALF_PI;
    private static final float GLOW_RADIUS_MULTIPLIER = 1.5F;
    private static final float CORE_RADIUS_MULTIPLIER = 0.5F;
    private static final int UNUSED_LIGHT = 0;
    private static final int RED = 0;
    private static final int GREEN = 1;
    private static final int BLUE = 2;

    private static final List<BoreStreamInstance> BORES = new ArrayList<>();
    private static final List<VoidStreamInstance> VOIDS = new ArrayList<>();

    private BoreVoidStreamManager() {}

    public static void addBore(BoreStreamInstance instance) {
        BORES.add(instance);
    }

    public static void addVoid(VoidStreamInstance instance) {
        VOIDS.add(instance);
    }

    @Override
    protected Collection<IFXInstance> activeInstances() {
        throw new UnsupportedOperationException("BoreVoidStreamManager overrides tick handling directly");
    }

    @Override
    public void clear() {
        BORES.clear();
        VOIDS.clear();
    }

    @Override
    public void tickAll(ClientLevel level) {
        advance(BORES);
        advance(VOIDS);
    }

    private static void advance(List<? extends IFXInstance> instances) {
        instances.removeIf(BoreVoidStreamManager::step);
    }

    private static boolean step(IFXInstance instance) {
        instance.tick();
        return instance.isExpired();
    }

    @Override
    public void renderAll(SubmitNodeCollector collector, Camera camera, float partialTick) {
        if (BORES.isEmpty() && VOIDS.isEmpty()) {
            return;
        }
        double camX = camera.position().x;
        double camY = camera.position().y;
        double camZ = camera.position().z;
        drawBores(collector, camX, camY, camZ, partialTick);
        if (!VOIDS.isEmpty()) {
            float yaw = Mth.positiveModulo((float) Math.toRadians(camera.yRot()), TWO_PI) / TWO_PI;
            float pitch = ((float) Math.toRadians(camera.xRot()) + HALF_PI) / Mth.PI;
            drawVoids(collector.order(0), VoidStreamRenderType.ADDITIVE, GLOW_RADIUS_MULTIPLIER, yaw, pitch, camX, camY, camZ, partialTick);
            drawVoids(collector.order(1), VoidStreamRenderType.TRANSLUCENT, CORE_RADIUS_MULTIPLIER, yaw, pitch, camX, camY, camZ, partialTick);
        }
    }

    private static void drawBores(OrderedSubmitNodeCollector collector, double camX, double camY, double camZ, float partialTick) {
        if (BORES.isEmpty()) {
            return;
        }
        List<StreamInstance.Snapshot> snapshots = new ArrayList<>();
        for (BoreStreamInstance bore : BORES) {
            snapshots.add(bore.snapshot(partialTick));
        }
        TTWorldSubmits.afterTerrain(collector, EssentiaStreamRenderType.RENDER_TYPE, (unused, consumer) -> {
            PoseStack poseStack = new PoseStack();
            for (StreamInstance.Snapshot snapshot : snapshots) {
                emit(poseStack, consumer, snapshot, camX, camY, camZ);
            }
        });
    }

    private static void drawVoids(OrderedSubmitNodeCollector collector, RenderType type, float radiusMultiplier, float yaw, float pitch, double camX, double camY, double camZ, float partialTick) {
        List<StreamInstance.Snapshot> snapshots = new ArrayList<>();
        for (VoidStreamInstance stream : VOIDS) {
            StreamInstance.Snapshot snapshot = stream.snapshotWithRadiusMul(partialTick, radiusMultiplier);
            if (snapshot != null) {
                packAngles(snapshot.colours(), yaw, pitch);
            }
            snapshots.add(snapshot);
        }
        TTWorldSubmits.afterTerrain(collector, type, (unused, consumer) -> {
            PoseStack poseStack = new PoseStack();
            for (StreamInstance.Snapshot snapshot : snapshots) {
                emit(poseStack, consumer, snapshot, camX, camY, camZ);
            }
        });
    }

    private static void emit(PoseStack poseStack, VertexConsumer consumer, StreamInstance.Snapshot snapshot, double camX, double camY, double camZ) {
        if (snapshot == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(snapshot.originX() - camX, snapshot.originY() - camY, snapshot.originZ() - camZ);
        PolyCone.render(poseStack, consumer, snapshot.points(), snapshot.colours(), snapshot.radii(), UNUSED_LIGHT, snapshot.texSlice(), snapshot.start());
        poseStack.popPose();
    }

    private static void packAngles(float[][] colours, float yaw, float pitch) {
        for (float[] colour : colours) {
            colour[RED] = yaw;
            colour[GREEN] = pitch;
            colour[BLUE] = 0.0F;
        }
    }
}
