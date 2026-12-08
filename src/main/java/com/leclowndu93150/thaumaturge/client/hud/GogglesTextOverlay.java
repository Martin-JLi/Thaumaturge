package com.leclowndu93150.thaumaturge.client.hud;

import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import com.leclowndu93150.thaumaturge.client.hud.goggles.BillboardTextRenderer;
import com.leclowndu93150.thaumaturge.client.hud.goggles.GogglesReadout;
import com.leclowndu93150.thaumaturge.client.hud.goggles.GogglesReadoutResolver;
import com.leclowndu93150.thaumaturge.client.hud.goggles.PositionedLine;
import com.leclowndu93150.thaumaturge.client.hud.goggles.ReadoutLayout;
import com.leclowndu93150.thaumaturge.client.hud.goggles.ReadoutLayouter;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import org.jspecify.annotations.Nullable;

public final class GogglesTextOverlay {
    private GogglesTextOverlay() {}

    static void submit(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos target = targetedBlock(mc);
        if (target == null) {
            return;
        }
        GogglesReadoutResolver.resolve(mc.level, target).ifPresent(readout -> draw(context.poseStack(), context.submitNodeCollector(), mc, target, readout));
    }

    private static @Nullable BlockPos targetedBlock(Minecraft mc) {
        boolean viewing = mc.level != null && mc.player != null && !mc.gui.hud.isHidden();
        if (!viewing || !GogglesAccess.wearsRevealingGear(mc.player)) {
            return null;
        }
        HitResult result = mc.hitResult;
        return result instanceof BlockHitResult hit && result.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
    }

    private static void draw(PoseStack poseStack, SubmitNodeCollector collector, Minecraft mc, BlockPos target, GogglesReadout readout) {
        ReadoutLayout layout = ReadoutLayout.STANDARD;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        List<PositionedLine> lines = ReadoutLayouter.layout(target, readout, layout);
        BillboardTextRenderer.drawAll(poseStack, mc.font, collector, eye, lines, layout);
    }
}
