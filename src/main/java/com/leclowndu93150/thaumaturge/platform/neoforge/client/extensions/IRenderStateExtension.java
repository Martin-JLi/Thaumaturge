package com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions;

import net.minecraft.util.context.ContextKey;
import org.jspecify.annotations.Nullable;

/**
 * Injected into {@code EntityRenderState} and {@code MapRenderState}: custom render data keyed by {@link ContextKey}.
 * Implemented at runtime by {@code platform.mixin.client.RenderStateMixin}.
 */
public interface IRenderStateExtension {
    default <T> @Nullable T getRenderData(ContextKey<T> key) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    default <T> void setRenderData(ContextKey<T> key, @Nullable T data) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    /** Clears all custom render data; called before render state modifiers run. */
    default void resetRenderData() {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    default <T> T getRenderDataOrThrow(ContextKey<T> key) {
        T data = getRenderData(key);
        if (data == null) {
            throw new IllegalStateException("No value associated for key " + key);
        }
        return data;
    }

    default <T> T getRenderDataOrDefault(ContextKey<T> key, T defaultVal) {
        T data = getRenderData(key);
        return data == null ? defaultVal : data;
    }
}
