package com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions;

import java.util.Map;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerModelType;

/**
 * Injected into {@code EntityRenderDispatcher}: NeoForge 26.3's {@code getPlayerRenderers}/{@code getMannequinRenderers}
 * plus the 26.1 {@code getPlayerRenderer(AbstractClientPlayer)} still used by Thaumaturge. Implemented by
 * {@code EntityRenderDispatcherAccessorMixin}.
 */
public interface IEntityRenderDispatcherExtension {
    default Map<PlayerModelType, EntityRenderer<? extends Avatar, ?>> getPlayerRenderers() {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    default Map<PlayerModelType, EntityRenderer<? extends Avatar, ?>> getMannequinRenderers() {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    default AvatarRenderer<AbstractClientPlayer> getPlayerRenderer(AbstractClientPlayer player) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }
}
