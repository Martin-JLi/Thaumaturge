package com.leclowndu93150.thaumaturge.client.effect.rendertype;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.effect.pipeline.TTFXPipelines;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class ArcRenderType {
    public static final Identifier TEXTURE = TTIds.rl("textures/effect/beamh.png");

    public static final RenderPipeline PIPELINE = TTFXPipelines.additiveTextured(TTIds.rl("pipeline/arc"));

    public static final RenderType RENDER_TYPE = RenderType.create("thaumaturge_arc", TTFXPipelines.setup(PIPELINE).withTexture("Sampler0", TEXTURE).createRenderSetup());

    @SubscribeEvent
    static void register(RegisterRenderPipelinesEvent event) {
        TTFXPipelines.register(event, PIPELINE);
    }

    private ArcRenderType() {}
}
