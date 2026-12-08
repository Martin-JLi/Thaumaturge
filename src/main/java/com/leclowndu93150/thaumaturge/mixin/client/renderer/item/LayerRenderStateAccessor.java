package com.leclowndu93150.thaumaturge.mixin.client.renderer.item;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 26.3 replaced the layer's mutable quad list ({@code prepareQuadList}) with an immutable {@link ItemQuads}. */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface LayerRenderStateAccessor {
    @Accessor("quads")
    ItemQuads thaumaturge$quads();
}
