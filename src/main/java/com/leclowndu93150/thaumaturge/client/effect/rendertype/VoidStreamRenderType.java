package com.leclowndu93150.thaumaturge.client.effect.rendertype;

import com.leclowndu93150.thaumaturge.client.effect.pipeline.TTFXPipelines;
import com.leclowndu93150.thaumaturge.TTIds;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class VoidStreamRenderType {
    public static final Identifier TEXTURE = AbstractEndPortalRenderer.END_PORTAL_LOCATION;
    private static final Identifier SHADER = TTIds.rl("core/void_stream");

    private static final RenderPipeline.Snippet BASE = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.GLOBALS).withBindGroupLayout(BindGroupLayouts.SAMPLER0).withVertexShader(SHADER).withFragmentShader(SHADER)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS).withCull(false).buildSnippet();

    public static final RenderPipeline ADDITIVE_PIPELINE = TTFXPipelines.blended(RenderPipeline.builder(BASE), TTIds.rl("pipeline/void_stream_add"), TTFXPipelines.ADDITIVE, false);

    public static final RenderPipeline TRANSLUCENT_PIPELINE = TTFXPipelines.blended(RenderPipeline.builder(BASE), TTIds.rl("pipeline/void_stream_tr"), BlendFunction.TRANSLUCENT,
            new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true));

    public static final RenderType ADDITIVE = RenderType.create("thaumaturge_void_stream_add", TTFXPipelines.setup(ADDITIVE_PIPELINE).withTexture("Sampler0", TEXTURE).createRenderSetup());

    public static final RenderType TRANSLUCENT = RenderType.create("thaumaturge_void_stream_tr", TTFXPipelines.setup(TRANSLUCENT_PIPELINE).withTexture("Sampler0", TEXTURE).createRenderSetup());

    @SubscribeEvent
    static void register(RegisterRenderPipelinesEvent event) {
        TTFXPipelines.register(event, ADDITIVE_PIPELINE);
        TTFXPipelines.register(event, TRANSLUCENT_PIPELINE);
    }

    private VoidStreamRenderType() {}
}
