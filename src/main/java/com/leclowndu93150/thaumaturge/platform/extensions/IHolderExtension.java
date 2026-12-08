package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Subset of NeoForge's {@code IHolderExtension}, injected into {@link Holder}. */
@SuppressWarnings("unchecked")
public interface IHolderExtension<T> {
    /** {@return the holder that this holder wraps} */
    default Holder<T> getDelegate() {
        return (Holder<T>) this;
    }

    /** @deprecated NeoForge 26.3: use {@link #key()} or {@link #keyOrNull()} */
    @Deprecated
    default @Nullable ResourceKey<T> getKey() {
        return ((Holder<T>) this).unwrapKey().orElse(null);
    }

    default ResourceKey<T> key() {
        return ((Holder<T>) this).unwrapKey().orElseThrow();
    }

    default @Nullable ResourceKey<T> keyOrNull() {
        return ((Holder<T>) this).unwrapKey().orElse(null);
    }
}
