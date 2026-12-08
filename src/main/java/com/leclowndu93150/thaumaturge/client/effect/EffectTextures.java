package com.leclowndu93150.thaumaturge.client.effect;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.AddClientReloadListenersEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class EffectTextures {
    private EffectTextures() {}

    @SubscribeEvent
    static void onAddReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(TTIds.rl("effect_textures"), (ResourceManagerReloadListener) EffectTextures::preload);
    }

    private static void preload(ResourceManager manager) {
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        for (String directory : new String[]{"textures/effect", "textures/misc"}) {
            for (Identifier id : manager.listResources(directory, path -> path.getPath().endsWith(".png")).keySet()) {
                if (id.getNamespace().equals(TTIds.MODID)) {
                    textures.getTexture(id);
                }
            }
        }
    }
}
