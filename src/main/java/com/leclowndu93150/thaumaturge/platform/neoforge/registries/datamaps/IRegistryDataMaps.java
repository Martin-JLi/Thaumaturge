package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** NeoForge's {@code IRegistryExtension} data map accessors, injected into {@link Registry}. */
public interface IRegistryDataMaps<R> {
    default <T> @Nullable T getData(DataMapType<R, T> type, ResourceKey<R> key) {
        return DataMapStore.get(type, key);
    }

    default <T> Map<ResourceKey<R>, T> getDataMap(DataMapType<R, T> type) {
        return DataMapStore.getMap(type);
    }
}
