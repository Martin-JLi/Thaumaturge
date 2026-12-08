package com.leclowndu93150.thaumaturge.mixin.client.renderer.rendertype;

import com.leclowndu93150.thaumaturge.compat.iris.IrisCompat;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import com.mojang.blaze3d.systems.SamplerCache;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With an Iris shader pack active, Iris' replacement programs sample the overlay and lightmap for any vertex format that
 * carries UV1/UV2, so those textures are bound even for render setups that do not request them.
 */
@Mixin(RenderSetup.class)
public abstract class RenderSetupMixin {
    private static final String OVERLAY_SAMPLER = "Sampler1";
    private static final String LIGHTMAP_SAMPLER = "Sampler2";

    @Shadow
    @Final
    RenderPipeline pipeline;

    @Shadow
    @Final
    boolean useLightmap;

    @Shadow
    @Final
    boolean useOverlay;

    @ModifyReturnValue(method = "prepareTextures", at = @At("RETURN"))
    private List<PreparedRenderType.Texture> thaumaturge$bindVertexSamplers(List<PreparedRenderType.Texture> textures, TextureManager textureManager, SamplerCache samplerCache, GpuTextureView overlayTexture, GpuTextureView lightmapTexture) {
        VertexFormat format = pipeline.getVertexFormatBinding(0);
        if (format == null) {
            return textures;
        }
        boolean overlay = !useOverlay && format.contains("UV1");
        boolean lightmap = !useLightmap && format.contains("UV2");
        if (!overlay && !lightmap || !IrisCompat.shaderPackInUse()) {
            return textures;
        }
        List<PreparedRenderType.Texture> result = new ArrayList<>(textures);
        if (overlay && result.stream().noneMatch(texture -> texture.name().equals(OVERLAY_SAMPLER))) {
            result.add(new PreparedRenderType.Texture(OVERLAY_SAMPLER, overlayTexture, samplerCache.getClampToEdge(FilterMode.LINEAR)));
        }
        if (lightmap && result.stream().noneMatch(texture -> texture.name().equals(LIGHTMAP_SAMPLER))) {
            result.add(new PreparedRenderType.Texture(LIGHTMAP_SAMPLER, lightmapTexture, samplerCache.getClampToEdge(FilterMode.LINEAR)));
        }
        return result;
    }
}
