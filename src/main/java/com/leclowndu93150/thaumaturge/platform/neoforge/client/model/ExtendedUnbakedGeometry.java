package com.leclowndu93150.thaumaturge.platform.neoforge.client.model;

import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.util.context.ContextMap;

/**
 * Base interface for unbaked geometry which wants to receive the additional properties collected from the model
 * hierarchy (see {@link AdditionalPropertiesProvider}). The platform passes them in via a mixin on the vanilla bake
 * call sites, mirroring NeoForge's {@code UnbakedGeometry} patch.
 */
@FunctionalInterface
public interface ExtendedUnbakedGeometry extends UnbakedGeometry {
    @Override
    default QuadCollection bake(TextureSlots textureSlots, ModelBaker modelBaker, ModelState modelState, ModelDebugName name) {
        return bake(textureSlots, modelBaker, modelState, name, ContextMap.EMPTY);
    }

    QuadCollection bake(TextureSlots textureSlots, ModelBaker baker, ModelState state, ModelDebugName debugName, ContextMap additionalProperties);
}
