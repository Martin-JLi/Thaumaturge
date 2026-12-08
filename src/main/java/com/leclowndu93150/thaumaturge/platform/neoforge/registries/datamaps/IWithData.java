package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import net.minecraft.core.Holder;
import org.jspecify.annotations.Nullable;

/**
 * Data map lookup injected into {@link Holder} (NeoForge's {@code Holder#getData}): resolves for registry references
 * with a bound key, {@code null} for direct holders.
 */
public interface IWithData<R> {
    @SuppressWarnings("unchecked")
    default <T> @Nullable T getData(DataMapType<R, T> type) {
        return DataMapStore.get(type, (Holder<R>) this);
    }
}
