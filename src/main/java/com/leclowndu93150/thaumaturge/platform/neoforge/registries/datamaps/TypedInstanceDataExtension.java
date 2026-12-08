package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import net.minecraft.core.TypedInstance;
import org.jspecify.annotations.Nullable;

/** NeoForge 26.3 {@code TypedInstanceExtension#getData}, injected into {@link TypedInstance} (ItemStack, BlockState, ...). */
public interface TypedInstanceDataExtension<R> {
    @SuppressWarnings("unchecked")
    default <T> @Nullable T getData(DataMapType<R, T> type) {
        return DataMapStore.get(type, ((TypedInstance<R>) this).typeHolder());
    }
}
