package com.leclowndu93150.thaumaturge.client.effect.manager;

import com.leclowndu93150.thaumaturge.TTIds;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class FXManagerRegistry {
    private static final List<AbstractFXManager<?>> MANAGERS = List.of(BeamManager.INSTANCE, EssentiaStreamManager.INSTANCE, BoreVoidStreamManager.INSTANCE, BoreDigEffectManager.INSTANCE);

    private FXManagerRegistry() {}

    public static void clearAll() {
        for (AbstractFXManager<?> manager : MANAGERS) {
            manager.clear();
        }
    }

    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ClientLevel cl))
            return;
        for (AbstractFXManager<?> m : MANAGERS)
            m.tickAll(cl);
    }

    /** Submits every manager's live effects; called from {@code WorldRenderHooks} during level submit collection. */
    public static void submit(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        Camera camera = mc.gameRenderer.mainCamera();
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (AbstractFXManager<?> m : MANAGERS)
            m.renderAll(context.submitNodeCollector(), camera, partialTick);
    }
}
