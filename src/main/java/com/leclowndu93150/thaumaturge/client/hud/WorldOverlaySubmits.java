package com.leclowndu93150.thaumaturge.client.hud;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.casters.ArchitectOverlayRenderer;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.FMLClientSetupEvent;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/**
 * World-space HUD overlays. Immediate-mode buffers are gone in 26.3, so these overlays submit their geometry to the
 * level's {@link net.minecraft.client.renderer.SubmitNodeCollector} (Fabric's equivalent of NeoForge's
 * {@code SubmitCustomGeometryEvent}) instead of drawing in {@code RenderLevelStageEvent.AfterWeather}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class WorldOverlaySubmits {
    private WorldOverlaySubmits() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            ArchitectOverlayRenderer.submit(context);
            GogglesWorldOverlay.submit(context);
            ThaumometerAspectOverlay.submit(context);
            GogglesTextOverlay.submit(context);
            RelayTextOverlay.submit(context);
        });
    }
}
