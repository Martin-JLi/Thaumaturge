package com.leclowndu93150.thaumaturge.client.warp;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.render.FogPlanes;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientPlayerNetworkEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ViewportEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = TTIds.MODID)
public final class WarpFogEvents {
    private static final float MIST_FAR_PLANE = 12.0F;
    private static final float MIST_NEAR_PLANE = 2.0F;

    private WarpFogEvents() {}

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (WarpFogState.active()) {
            applyMist(event.getFogData());
        }
    }

    private static void applyMist(FogData fog) {
        FogPlanes.pullToward(fog, WarpFogState.intensity(), MIST_NEAR_PLANE, MIST_FAR_PLANE);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LocalPlayer)) {
            return;
        }
        WarpFogState.tick();
    }

    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        WarpFogState.reset();
    }
}
