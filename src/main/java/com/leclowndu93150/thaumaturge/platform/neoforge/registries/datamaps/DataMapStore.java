package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/**
 * Registered data map types and their current values, keyed by registry. NeoForge stores the values on the registry
 * objects; a single JVM-wide store is equivalent here because integrated server and client share static registries
 * and synced data maps are not sent over in-memory connections (same as NeoForge).
 */
public final class DataMapStore {
    private static final Map<ResourceKey<? extends Registry<?>>, Map<Identifier, DataMapType<?, ?>>> TYPES = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<? extends Registry<?>>, Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>>> VALUES = new ConcurrentHashMap<>();

    private DataMapStore() {}

    static synchronized void register(DataMapType<?, ?> type) {
        Map<Identifier, DataMapType<?, ?>> map = TYPES.computeIfAbsent(type.registryKey(), k -> new ConcurrentHashMap<>());
        if (map.putIfAbsent(type.id(), type) != null) {
            throw new IllegalArgumentException("Tried to register data map type with ID " + type.id() + " to registry " + type.registryKey().identifier() + " twice");
        }
    }

    public static Map<ResourceKey<? extends Registry<?>>, Map<Identifier, DataMapType<?, ?>>> types() {
        return TYPES;
    }

    @SuppressWarnings("unchecked")
    public static <R> @Nullable DataMapType<R, ?> getType(ResourceKey<? extends Registry<R>> registry, Identifier id) {
        Map<Identifier, DataMapType<?, ?>> map = TYPES.get(registry);
        return map == null ? null : (DataMapType<R, ?>) map.get(id);
    }

    public static Collection<DataMapType<?, ?>> typesOf(ResourceKey<? extends Registry<?>> registry) {
        Map<Identifier, DataMapType<?, ?>> map = TYPES.get(registry);
        return map == null ? List.of() : map.values();
    }

    @SuppressWarnings("unchecked")
    public static <R, T> @Nullable T get(DataMapType<R, T> type, ResourceKey<R> key) {
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> maps = VALUES.get(type.registryKey());
        if (maps == null) {
            return null;
        }
        Map<ResourceKey<?>, ?> values = maps.get(type);
        return values == null ? null : (T) values.get(key);
    }

    public static <R, T> @Nullable T get(DataMapType<R, T> type, Holder<R> holder) {
        return holder.unwrapKey().filter(key -> key.isFor(type.registryKey())).map(key -> get(type, key)).orElse(null);
    }

    @SuppressWarnings("unchecked")
    public static <R, T> Map<ResourceKey<R>, T> getMap(DataMapType<R, T> type) {
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> maps = VALUES.get(type.registryKey());
        Map<ResourceKey<?>, ?> values = maps == null ? null : maps.get(type);
        return values == null ? Map.of() : (Map<ResourceKey<R>, T>) (Map<?, ?>) values;
    }

    /** Replaces all data maps of a registry. */
    static void setAll(ResourceKey<? extends Registry<?>> registry, Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> maps) {
        VALUES.put(registry, new HashMap<>(maps));
    }

    static Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> getAll(ResourceKey<? extends Registry<?>> registry) {
        return VALUES.getOrDefault(registry, Map.of());
    }
}
