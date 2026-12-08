package com.leclowndu93150.thaumaturge.client.effect.pipeline;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterRenderPipelinesEvent;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class TTRenderPipelines {
    private static final BlendFunction TC_ADDITIVE = TTFXPipelines.ADDITIVE;
    private static final Identifier FX_FRAGMENT = TTIds.rl("core/tc_fx");
    private static final Identifier ENDER_SHADER = TTIds.rl("core/tc_ender");
    private static final float FX_ALPHA_TEST_THRESHOLD = 1.0F / 255.0F;
    private static final float ENTITY_ALPHA_CUTOUT = 0.1F;

    private static final RenderPipeline.Snippet RIFT_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.SAMPLER0).withVertexShader(ENDER_SHADER).withFragmentShader(ENDER_SHADER)
            .withVertexBinding(0, DefaultVertexFormat.POSITION).withPrimitiveTopology(PrimitiveTopology.QUADS).withDepthStencilState(DepthStencilState.DEFAULT).withCull(false).buildSnippet();

    private static final RenderPipeline.Snippet FLAT_ENTITY_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET).withVertexShader("core/entity").withFragmentShader("core/entity")
            .withShaderDefine("NO_OVERLAY").withShaderDefine("NO_CARDINAL_LIGHTING").withBindGroupLayout(BindGroupLayouts.SAMPLER0).withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS).withDepthStencilState(DepthStencilState.DEFAULT).withCull(false).buildSnippet();

    private static final RenderPipeline.Snippet SPARKLE_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET).withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning").withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).buildSnippet();

    public static final RenderPipeline FX_ADDITIVE = TTFXPipelines.blended(fx(), TTIds.rl("pipeline/fx_additive"), TC_ADDITIVE, false);

    public static final RenderPipeline FX_ADDITIVE_ALPHA_TEST = TTFXPipelines.blended(fx().withShaderDefine("ALPHA_CUTOUT", FX_ALPHA_TEST_THRESHOLD), TTIds.rl("pipeline/fx_additive_alpha_test"),
            TC_ADDITIVE, false);

    public static final RenderPipeline FX_TRANSLUCENT = TTFXPipelines.blended(fx(), TTIds.rl("pipeline/fx_translucent"), BlendFunction.TRANSLUCENT, false);

    public static final RenderPipeline FX_ADDITIVE_NO_DEPTH = TTFXPipelines.blended(fx(), TTIds.rl("pipeline/fx_additive_no_depth"), TC_ADDITIVE, true);

    public static final RenderPipeline FX_TRANSLUCENT_NO_DEPTH = TTFXPipelines.blended(fx(), TTIds.rl("pipeline/fx_translucent_no_depth"), BlendFunction.TRANSLUCENT, true);

    public static final RenderPipeline SPARKLE = TTFXPipelines.blended(RenderPipeline.builder(SPARKLE_SNIPPET).withCull(false), TTIds.rl("pipeline/sparkle"), BlendFunction.LIGHTNING, false);

    public static final RenderPipeline RIFT_GLOW = TTFXPipelines.blended(RenderPipeline.builder(RIFT_SNIPPET), TTIds.rl("pipeline/rift_glow"), TC_ADDITIVE, false);

    public static final RenderPipeline RIFT_GLOW_NO_DEPTH = TTFXPipelines.blended(RenderPipeline.builder(RIFT_SNIPPET), TTIds.rl("pipeline/rift_glow_no_depth"), TC_ADDITIVE, true);

    public static final RenderPipeline RIFT_SOLID = TTFXPipelines.blended(RenderPipeline.builder(RIFT_SNIPPET), TTIds.rl("pipeline/rift_solid"), BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT);

    public static final RenderPipeline HOLE_SURFACE = RenderPipeline.builder(RIFT_SNIPPET).withLocation(TTIds.rl("pipeline/hole_surface")).withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline PORTAL_SURFACE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET).withLocation(TTIds.rl("pipeline/portal_surface"))
            .withVertexShader(TTIds.rl("core/tc_portal")).withFragmentShader(TTIds.rl("core/tc_portal")).withVertexBinding(0, DefaultVertexFormat.POSITION)
            .withPrimitiveTopology(PrimitiveTopology.QUADS).withDepthStencilState(DepthStencilState.DEFAULT).withColorTargetState(ColorTargetState.DEFAULT).withCull(false).build();

    public static final RenderPipeline SPARKLE_CULLED = TTFXPipelines.blended(RenderPipeline.builder(SPARKLE_SNIPPET), TTIds.rl("pipeline/sparkle_culled"), BlendFunction.LIGHTNING, false);

    public static final RenderPipeline ENTITY_CUTOUT_FLAT = RenderPipeline.builder(FLAT_ENTITY_SNIPPET).withLocation(TTIds.rl("pipeline/entity_cutout_flat"))
            .withShaderDefine("ALPHA_CUTOUT", ENTITY_ALPHA_CUTOUT).withBindGroupLayout(BindGroupLayouts.SAMPLER2).withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline ENTITY_TRANSLUCENT_FLAT = TTFXPipelines.blended(
            RenderPipeline.builder(FLAT_ENTITY_SNIPPET).withShaderDefine("ALPHA_CUTOUT", ENTITY_ALPHA_CUTOUT).withBindGroupLayout(BindGroupLayouts.SAMPLER2),
            TTIds.rl("pipeline/entity_translucent_flat"), BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT);

    public static final RenderPipeline ENTITY_ADDITIVE_EMISSIVE = TTFXPipelines.blended(RenderPipeline.builder(FLAT_ENTITY_SNIPPET).withShaderDefine("EMISSIVE"),
            TTIds.rl("pipeline/entity_additive_emissive"), TC_ADDITIVE, false);

    public static final RenderPipeline ENTITY_TRANSLUCENT_NO_DEPTH = TTFXPipelines.blended(RenderPipeline.builder(FLAT_ENTITY_SNIPPET).withShaderDefine("EMISSIVE"),
            TTIds.rl("pipeline/entity_translucent_no_depth"), BlendFunction.TRANSLUCENT, true);

    public static final RenderPipeline ENTITY_TRANSLUCENT_TEST_ONLY = TTFXPipelines.blended(RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET).withShaderDefine("ALPHA_CUTOUT", ENTITY_ALPHA_CUTOUT)
            .withShaderDefine("PER_FACE_LIGHTING").withBindGroupLayout(BindGroupLayouts.SAMPLER1).withCull(false), TTIds.rl("pipeline/entity_translucent_test_only"), BlendFunction.TRANSLUCENT, false);

    public static final RenderPipeline GUI_TEXTURED_ADDITIVE = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET).withLocation(TTIds.rl("pipeline/gui_textured_additive"))
            .withColorTargetState(new ColorTargetState(TC_ADDITIVE)).build();

    private static RenderPipeline.Builder fx() {
        return RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET).withFragmentShader(FX_FRAGMENT).withCull(false);
    }

    @SubscribeEvent
    static void register(RegisterRenderPipelinesEvent event) {
        TTFXPipelines.register(event, FX_ADDITIVE);
        TTFXPipelines.register(event, FX_ADDITIVE_ALPHA_TEST);
        TTFXPipelines.register(event, RIFT_GLOW);
        TTFXPipelines.register(event, RIFT_GLOW_NO_DEPTH);
        TTFXPipelines.register(event, RIFT_SOLID);
        TTFXPipelines.register(event, HOLE_SURFACE);
        TTFXPipelines.register(event, PORTAL_SURFACE);
        TTFXPipelines.register(event, FX_TRANSLUCENT);
        TTFXPipelines.register(event, FX_ADDITIVE_NO_DEPTH);
        TTFXPipelines.register(event, FX_TRANSLUCENT_NO_DEPTH);
        TTFXPipelines.register(event, GUI_TEXTURED_ADDITIVE);
        TTFXPipelines.register(event, SPARKLE);
        TTFXPipelines.register(event, SPARKLE_CULLED);
        TTFXPipelines.register(event, ENTITY_CUTOUT_FLAT);
        TTFXPipelines.register(event, ENTITY_TRANSLUCENT_FLAT);
        TTFXPipelines.register(event, ENTITY_ADDITIVE_EMISSIVE);
        TTFXPipelines.register(event, ENTITY_TRANSLUCENT_NO_DEPTH);
        TTFXPipelines.register(event, ENTITY_TRANSLUCENT_TEST_ONLY);
    }

    private TTRenderPipelines() {}
}
