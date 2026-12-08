package com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.ApiStatus;

/** Storage and dispatch for render state modifiers registered in {@link RegisterRenderStateModifiersEvent}. */
public final class RenderStateExtensions {
    private RenderStateExtensions() {}

    private static final Map<Class<?>, Collection<BiConsumer<?, ?>>> ENTITY = new Reference2ObjectArrayMap<>();
    private static final Map<Class<?>, Collection<BiConsumer<?, ?>>> ENTITY_CACHE = new ConcurrentHashMap<>();
    private static final List<BiConsumer<MapItemSavedData, MapRenderState>> MAP = new ObjectArrayList<>();

    /** Called at the end of {@code EntityRenderer#createRenderState(Entity, float)}, as in NeoForge. */
    @SuppressWarnings("unchecked")
    @ApiStatus.Internal
    public static <E extends Entity, S extends EntityRenderState> void onUpdateEntityRenderState(EntityRenderer<E, S> renderer, E entity, S renderState) {
        renderState.resetRenderData();
        var modifiers = (Collection<BiConsumer<E, S>>) (Object) ENTITY_CACHE.computeIfAbsent(renderer.getClass(), aClass -> {
            var builder = ImmutableList.<BiConsumer<?, ?>>builder();
            for (var entry : ENTITY.entrySet()) {
                if (entry.getKey().isAssignableFrom(aClass)) {
                    builder.addAll(entry.getValue());
                }
            }
            return builder.build();
        });
        for (BiConsumer<E, S> modifier : modifiers) {
            modifier.accept(entity, renderState);
        }
    }

    /** Called after {@code MapRenderer#extractRenderState}, as in NeoForge. */
    @ApiStatus.Internal
    public static void onUpdateMapRenderState(MapItemSavedData mapItemSavedData, MapRenderState renderState) {
        renderState.resetRenderData();
        for (BiConsumer<MapItemSavedData, MapRenderState> modifier : MAP) {
            modifier.accept(mapItemSavedData, renderState);
        }
    }

    static void registerEntity(Class<?> baseRenderer, BiConsumer<?, ?> modifier) {
        ENTITY.computeIfAbsent(baseRenderer, aClass -> new ObjectArrayList<>()).add(modifier);
        ENTITY_CACHE.clear();
    }

    static void registerMap(BiConsumer<MapItemSavedData, MapRenderState> modifier) {
        MAP.add(modifier);
    }
}
