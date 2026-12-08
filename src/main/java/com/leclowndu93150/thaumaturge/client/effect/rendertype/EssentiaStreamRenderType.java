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
public final class EssentiaStreamRenderType {
    public static final Identifier TEXTURE = TTIds.rl("textures/effect/essentia.png");

    public static final RenderPipeline PIPELINE = TTFXPipelines.translucentTextured(TTIds.rl("pipeline/essentia_stream"));

    public static final RenderType RENDER_TYPE = RenderType.create("thaumaturge_essentia_stream", TTFXPipelines.setup(PIPELINE).withTexture("Sampler0", TEXTURE).createRenderSetup());

    @SubscribeEvent
    static void register(RegisterRenderPipelinesEvent event) {
        TTFXPipelines.register(event, PIPELINE);
    }

    private EssentiaStreamRenderType() {}
}
