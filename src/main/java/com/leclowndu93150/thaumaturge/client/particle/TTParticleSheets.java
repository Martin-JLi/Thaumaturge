package com.leclowndu93150.thaumaturge.client.particle;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.AddClientReloadListenersEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class TTParticleSheets {
    private static final Map<String, ParticleSheet> SHEETS = new ConcurrentHashMap<>();

    private TTParticleSheets() {}

    public static ParticleSheet sheet(String name) {
        return SHEETS.computeIfAbsent(name, key -> new ParticleSheet(key, TTIds.rl("textures/particle/" + key + ".png")));
    }

    @SubscribeEvent
    static void onAddReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(TTIds.rl("particle_sheets"), (ResourceManagerReloadListener) manager -> {
            SHEETS.values().forEach(ParticleSheet::invalidate);
            TextureManager textures = Minecraft.getInstance().getTextureManager();
            for (Identifier id : manager.listResources("textures/particle", path -> path.getPath().endsWith(".png")).keySet()) {
                textures.getTexture(id);
            }
        });
    }
}
