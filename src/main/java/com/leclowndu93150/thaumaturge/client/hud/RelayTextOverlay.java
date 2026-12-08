package com.leclowndu93150.thaumaturge.client.hud;

import com.leclowndu93150.thaumaturge.content.device.BlockEntityRedstoneRelay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import org.jspecify.annotations.Nullable;

public final class RelayTextOverlay {
    private static final float TEXT_SCALE = 0.0125F;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final double KNOB_OFFSET = 0.25;
    private static final double TEXT_HEIGHT = 0.35;

    private RelayTextOverlay() {}

    static void submit(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos target = lookedAtBlock(mc);
        if (target == null || !(mc.level.getBlockEntity(target) instanceof BlockEntityRedstoneRelay relay)) {
            return;
        }
        Direction facing = mc.level.getBlockState(target).getValue(DiodeBlock.FACING);
        SubmitNodeCollector collector = context.submitNodeCollector();
        drawKnobValue(context.poseStack(), mc, collector, knobAnchor(target, facing, -1), relay.getOut());
        drawKnobValue(context.poseStack(), mc, collector, knobAnchor(target, facing, 1), relay.getIn());
    }

    private static @Nullable BlockPos lookedAtBlock(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.gui.hud.isHidden()) {
            return null;
        }
        HitResult result = mc.hitResult;
        if (result instanceof BlockHitResult hit && result.getType() == HitResult.Type.BLOCK) {
            return hit.getBlockPos();
        }
        return null;
    }

    private static Vec3 knobAnchor(BlockPos pos, Direction facing, int side) {
        double reach = side * KNOB_OFFSET;
        return new Vec3(pos.getX() + 0.5 + facing.getStepX() * reach, pos.getY() + TEXT_HEIGHT, pos.getZ() + 0.5 + facing.getStepZ() * reach);
    }

    private static void drawKnobValue(PoseStack poseStack, Minecraft mc, SubmitNodeCollector collector, Vec3 anchor, int value) {
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        Vec3 offset = anchor.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-offset.x, -offset.z));
        Component label = Component.literal(String.valueOf(value));
        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.rotate(Axis.YP.rotationDegrees(yaw + 180.0F));
        poseStack.scale(-TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
        float left = 1 - mc.font.width(label) / 2;
        collector.submitText(poseStack, left, 1.0F, label.getVisualOrderText(), true, Font.DisplayMode.SEE_THROUGH, LightCoordsUtil.FULL_BRIGHT, TEXT_COLOR, 0, 0);
        poseStack.popPose();
    }
}
