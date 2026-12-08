package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;

/** A resource backed by a registry object. */
public interface RegisteredResource<T> extends Resource, TypedInstance<T> {
    /** {@return the underlying registry object} */
    T value();

    default boolean is(Predicate<Holder<T>> predicate) {
        return predicate.test(typeHolder());
    }
}
