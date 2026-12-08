package com.leclowndu93150.thaumaturge.platform.neoforge.common.util;

import java.util.Objects;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/** A thread-safe memoizing supplier. */
public interface Lazy<T> extends Supplier<T> {
    static <T> Lazy<T> of(Supplier<T> supplier) {
        return new Concurrent<>(supplier);
    }

    final class Concurrent<T> implements Lazy<T> {
        private volatile @Nullable Supplier<T> supplier;
        private @Nullable T instance;

        private Concurrent(Supplier<T> supplier) {
            this.supplier = Objects.requireNonNull(supplier);
        }

        @Override
        public T get() {
            Supplier<T> local = supplier;
            if (local != null) {
                synchronized (this) {
                    local = supplier;
                    if (local != null) {
                        instance = local.get();
                        supplier = null;
                    }
                }
            }
            return instance;
        }
    }
}
