package com.leclowndu93150.thaumaturge.platform.neoforge.client.model;

import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.util.context.ContextMap;
import org.jspecify.annotations.Nullable;

/**
 * Replacement for NeoForge's {@code UnbakedModelExtension#fillAdditionalProperties}: unbaked models implementing this
 * contribute properties that are passed to {@link ExtendedUnbakedGeometry} when the model hierarchy is baked.
 */
public interface AdditionalPropertiesProvider {
    void fillAdditionalProperties(ContextMap.Builder propertiesBuilder);

    /** Collects the additional properties of a resolved model, root first so that children override parents. */
    static ContextMap findTopAdditionalProperties(ResolvedModel topModel) {
        ContextMap.Builder builder = ContextMap.builder();
        fill(topModel, builder);
        return builder.build();
    }

    private static void fill(@Nullable ResolvedModel model, ContextMap.Builder builder) {
        if (model != null) {
            fill(model.parent(), builder);
            UnbakedModel wrapped = model.wrapped();
            if (wrapped instanceof AdditionalPropertiesProvider provider) {
                provider.fillAdditionalProperties(builder);
            }
        }
    }
}
