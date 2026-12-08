package com.leclowndu93150.thaumaturge.client.accessory;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.compat.curio.ThaumaturgeCuriosCompat;
import com.leclowndu93150.thaumaturge.mixin.client.renderer.entity.LivingEntityRendererInvoker;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.EntityRenderersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate.AvatarRenderStateModifier;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;

/** Hooks {@link AccessoryLayer} into the player renderers and feeds it the worn accessories (synced to all clients). */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class AccessoryRenderEvents {
    private AccessoryRenderEvents() {}

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(skin);
            if (renderer != null) {
                ((LivingEntityRendererInvoker) renderer).thaumaturge$addLayer(new AccessoryLayer(renderer, event.getContext()));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AccessoryStateModifier());
    }

    private static final class AccessoryStateModifier extends AvatarRenderStateModifier {
        @Override
        public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
            if (!(avatar instanceof Player player)) {
                return;
            }
            ItemStack goggles = ThaumaturgeCuriosCompat.findCurio(player, stack -> stack.is(TTItems.GOGGLES_REVEALING.get()));
            ItemStack harness = ThaumaturgeCuriosCompat.findCurio(player, stack -> stack.is(TTItems.THAUMOSTATIC_HARNESS.get()));
            state.setRenderData(AccessoryLayer.GOGGLES, goggles.isEmpty() ? ItemStack.EMPTY : goggles.copy());
            state.setRenderData(AccessoryLayer.HARNESS, harness.isEmpty() ? ItemStack.EMPTY : harness.copy());
            state.setRenderData(AccessoryLayer.BAND, ThaumaturgeCuriosCompat.isCurioEquipped(player, TTItems.CURIOSITY_BAND.get()));
        }
    }
}
