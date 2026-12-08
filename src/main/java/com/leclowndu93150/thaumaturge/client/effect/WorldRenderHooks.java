package com.leclowndu93150.thaumaturge.client.effect;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.effect.manager.FXManagerRegistry;
import com.leclowndu93150.thaumaturge.client.golem.SealWorldRenderer;
import com.leclowndu93150.thaumaturge.client.warding.WardOverlayRenderer;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.FMLClientSetupEvent;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/**
 * Hooks the mod's world-space effect renderers into level submit collection. On 26.1 these drew straight into the
 * buffer source from {@code RenderLevelStageEvent.AfterWeather}; 26.3 renders everything through the feature system,
 * so they now submit during {@link LevelRenderEvents#COLLECT_SUBMITS}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class WorldRenderHooks {
    private WorldRenderHooks() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            FXManagerRegistry.submit(context);
            LateWorldRenderQueue.submit(context);
            SealWorldRenderer.submit(context);
            WardOverlayRenderer.submit(context);
        });
    }
}
