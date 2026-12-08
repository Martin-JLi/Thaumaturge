package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Map;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor {
    @Accessor("PIPELINES_BY_LOCATION")
    static Map<Identifier, RenderPipeline> thaumaturge$getPipelines() {
        throw new AssertionError();
    }

    @Accessor("OPTIONAL_PIPELINES_BY_LOCATION")
    static Map<Identifier, RenderPipeline> thaumaturge$getOptionalPipelines() {
        throw new AssertionError();
    }
}
