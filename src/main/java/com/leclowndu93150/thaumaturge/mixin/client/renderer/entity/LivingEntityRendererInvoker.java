package com.leclowndu93150.thaumaturge.mixin.client.renderer.entity;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** NeoForge widens {@code LivingEntityRenderer#addLayer} to public; Fabric reaches it through this invoker. */
@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererInvoker {
    @SuppressWarnings("rawtypes")
    @Invoker("addLayer")
    boolean thaumaturge$addLayer(RenderLayer layer);
}
