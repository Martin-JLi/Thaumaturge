package com.leclowndu93150.thaumaturge.client.accessory;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.mixin.client.renderer.entity.layers.HumanoidArmorLayerAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Draws worn accessories on players (replaces the Curios renderers): revealing goggles on the head, the thaumostatic
 * harness on the body (both through the vanilla armor renderer), and the curiosity band as a flat quad over the face.
 */
public final class AccessoryLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public static final ContextKey<ItemStack> GOGGLES = new ContextKey<>(TTIds.rl("accessory_goggles"));
    public static final ContextKey<ItemStack> HARNESS = new ContextKey<>(TTIds.rl("accessory_harness"));
    public static final ContextKey<Boolean> BAND = new ContextKey<>(TTIds.rl("accessory_band"));

    private static final Identifier BAND_TEXTURE = TTIds.rl("textures/item/curiosity_band_worn.png");
    private static final float BAND_HALF_WIDTH = 0.25F;
    private static final float BAND_TOP_Y = -0.5F;
    private static final float BAND_HEIGHT = 0.8125F;
    private static final float BAND_FACE_Z = -0.26F;
    private static final float BAND_HELMET_LIFT = 0.06F;

    private final HumanoidArmorLayer<AvatarRenderState, PlayerModel, ?> armorLayer;

    public AccessoryLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.armorLayer = new HumanoidArmorLayer<>(parent, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), part -> new PlayerModel(part, false)), context.getEquipmentRenderer());
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        ItemStack goggles = state.getRenderDataOrDefault(GOGGLES, ItemStack.EMPTY);
        if (!goggles.isEmpty()) {
            ((HumanoidArmorLayerAccessor) armorLayer).invokeRenderArmorPiece(poseStack, collector, goggles, EquipmentSlot.HEAD, lightCoords, state);
        }
        ItemStack harness = state.getRenderDataOrDefault(HARNESS, ItemStack.EMPTY);
        if (!harness.isEmpty()) {
            ((HumanoidArmorLayerAccessor) armorLayer).invokeRenderArmorPiece(poseStack, collector, harness, EquipmentSlot.CHEST, lightCoords, state);
        }
        if (state.getRenderDataOrDefault(BAND, false)) {
            submitBand(poseStack, collector, lightCoords, !state.headEquipment.isEmpty());
        }
    }

    private void submitBand(PoseStack poseStack, SubmitNodeCollector collector, int light, boolean helmeted) {
        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        float z = BAND_FACE_Z - (helmeted ? BAND_HELMET_LIFT : 0.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(BAND_TEXTURE), (pose, buffer) -> {
            vertex(buffer, pose, -BAND_HALF_WIDTH, BAND_TOP_Y, z, 0.0F, 0.0F, light);
            vertex(buffer, pose, -BAND_HALF_WIDTH, BAND_TOP_Y + BAND_HEIGHT, z, 0.0F, 1.0F, light);
            vertex(buffer, pose, BAND_HALF_WIDTH, BAND_TOP_Y + BAND_HEIGHT, z, 1.0F, 1.0F, light);
            vertex(buffer, pose, BAND_HALF_WIDTH, BAND_TOP_Y, z, 1.0F, 0.0F, light);
        });
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        buffer.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 0.0F, -1.0F);
    }
}
