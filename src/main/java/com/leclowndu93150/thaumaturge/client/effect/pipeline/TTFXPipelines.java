package com.leclowndu93150.thaumaturge.client.effect.pipeline;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterRenderPipelinesEvent;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Builders for the mod's textured FX pipelines, plus the OIT ("improved transparency") companions every blended
 * pipeline needs on 26.3: a blended render type drawn while improved transparency is enabled must carry an
 * {@link OitPipelineSet}, so each blended pipeline is paired with one here and render setups built through
 * {@link #setup(RenderPipeline)} pick it up automatically.
 */
public final class TTFXPipelines {
    /** Source-alpha additive blending, the old {@code SRC_ALPHA, ONE}. */
    public static final BlendFunction ADDITIVE = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE);
    /** Depth test against the scene without writing depth (26.3 uses reversed depth, so "nearer" is greater). */
    public static final DepthStencilState TEST_NO_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
    public static final DepthStencilState ALWAYS_NO_WRITE = new DepthStencilState(CompareOp.ALWAYS_PASS, false);

    private static final Identifier FX_SHADER = TTIds.rl("core/fx_tex_color");
    private static final Map<RenderPipeline, OitPipelineSet> OIT = new ConcurrentHashMap<>();

    private static final RenderPipeline.Snippet BASE = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0).withVertexShader(FX_SHADER).withFragmentShader(FX_SHADER).withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS).withCull(false).buildSnippet();

    private TTFXPipelines() {}

    public static RenderPipeline additiveTextured(Identifier location, Identifier fragmentShader) {
        return blended(RenderPipeline.builder(BASE).withFragmentShader(fragmentShader), location, ADDITIVE, false);
    }

    public static RenderPipeline additiveTextured(Identifier location) {
        return blended(RenderPipeline.builder(BASE), location, ADDITIVE, false);
    }

    public static RenderPipeline translucentTextured(Identifier location) {
        return blended(RenderPipeline.builder(BASE), location, BlendFunction.TRANSLUCENT, false);
    }

    public static RenderPipeline translucentTexturedNoDepth(Identifier location) {
        return blended(RenderPipeline.builder(BASE), location, BlendFunction.TRANSLUCENT, true);
    }

    public static RenderPipeline additiveTexturedNoDepth(Identifier location) {
        return blended(RenderPipeline.builder(BASE), location, ADDITIVE, true);
    }

    /**
     * Builds a blended pipeline from a builder that holds everything except the colour target and depth state, and
     * registers its OIT companion.
     */
    public static RenderPipeline blended(RenderPipeline.Builder base, Identifier location, BlendFunction blend, boolean noDepth) {
        return blended(base, location, blend, noDepth ? ALWAYS_NO_WRITE : TEST_NO_WRITE);
    }

    public static RenderPipeline blended(RenderPipeline.Builder base, Identifier location, BlendFunction blend, DepthStencilState depth) {
        RenderPipeline.Snippet snippet = base.buildSnippet();
        RenderPipeline pipeline = RenderPipeline.builder(snippet).withLocation(location).withColorTargetState(new ColorTargetState(blend)).withDepthStencilState(depth).build();
        registerOit(pipeline, snippet, isAdditive(blend), depth.depthTest() == CompareOp.ALWAYS_PASS);
        return pipeline;
    }

    private static boolean isAdditive(BlendFunction blend) {
        return blend.equals(ADDITIVE) || blend.equals(BlendFunction.LIGHTNING) || blend.equals(BlendFunction.ADDITIVE);
    }

    /**
     * Registers the OIT companion of a blended pipeline built from {@code snippet} (which must not set a colour
     * target). Additive blends are flagged {@code OIT_ADDITIVE} so they do not occlude in the OIT transmittance pass,
     * as vanilla does for lightning.
     */
    public static OitPipelineSet registerOit(RenderPipeline pipeline, RenderPipeline.Snippet snippet, boolean additive, boolean noDepth) {
        RenderPipeline.Builder builder = RenderPipeline.builder(snippet);
        if (additive) {
            builder.withShaderDefine("OIT_ADDITIVE");
        }
        Identifier location = pipeline.getLocation();
        OitPipelineSet.Builder oit = OitPipelineSet.builder(location.getNamespace() + "_" + location.getPath().replace("pipeline/", "").replace('/', '_'), builder);
        if (noDepth) {
            oit.withoutDepthTest();
        }
        OitPipelineSet set = oit.build();
        OIT.put(pipeline, set);
        return set;
    }

    public static @Nullable OitPipelineSet oit(RenderPipeline pipeline) {
        return OIT.get(pipeline);
    }

    /** Registers a pipeline and, when it has one, its OIT companion. */
    public static void register(RegisterRenderPipelinesEvent event, RenderPipeline pipeline) {
        event.registerPipeline(pipeline);
        OitPipelineSet oit = OIT.get(pipeline);
        if (oit != null) {
            event.registerOitPipelineSet(oit);
        }
    }

    /** A render setup builder for {@code pipeline} with its OIT companion attached when it has one. */
    public static RenderSetup.RenderSetupBuilder setup(RenderPipeline pipeline) {
        RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(pipeline);
        OitPipelineSet oit = OIT.get(pipeline);
        if (oit != null) {
            builder.setOitPipelines(oit);
        }
        return builder;
    }
}
