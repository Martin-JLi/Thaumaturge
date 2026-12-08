package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.IRenderStateExtension;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.util.context.ContextKey;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Implements {@link IRenderStateExtension} (NeoForge's {@code BaseRenderState}) on entity and map render states. */
@Mixin({EntityRenderState.class, MapRenderState.class})
abstract class RenderStateMixin implements IRenderStateExtension {
    @Unique
    private final Map<ContextKey<?>, Object> thaumaturge$renderData = new Reference2ObjectOpenHashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T getRenderData(ContextKey<T> key) {
        return (T) this.thaumaturge$renderData.get(key);
    }

    @Override
    public <T> void setRenderData(ContextKey<T> key, @Nullable T data) {
        if (data != null) {
            this.thaumaturge$renderData.put(key, data);
        } else {
            this.thaumaturge$renderData.remove(key);
        }
    }

    @Override
    public void resetRenderData() {
        this.thaumaturge$renderData.clear();
    }
}
