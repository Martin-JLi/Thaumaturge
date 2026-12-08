package com.leclowndu93150.thaumaturge.client.equipment;

import com.leclowndu93150.thaumaturge.mixin.client.renderer.entity.LivingEntityRendererInvoker;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.equipment.hover.HoverManager;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.EntityRenderersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate.AvatarRenderStateModifier;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class HoverRenderEvents {
    private HoverRenderEvents() {}

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(skin);
            if (renderer != null) {
                ((LivingEntityRendererInvoker) renderer).thaumaturge$addLayer(new HoverRingLayer(renderer));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new HoverStateModifier());
    }

    private static final class HoverStateModifier extends AvatarRenderStateModifier {
        @Override
        public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState renderState) {
            renderState.setRenderData(HoverRingLayer.HOVERING, avatar instanceof Player player && HoverManager.isHovering(player) && HoverManager.isWearingHoverGear(player));
        }
    }
}
