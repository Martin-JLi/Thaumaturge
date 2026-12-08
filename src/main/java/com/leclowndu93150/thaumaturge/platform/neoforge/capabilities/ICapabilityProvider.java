package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ICapabilityProvider<O, C extends @Nullable Object, T> {
    @Nullable
    T getCapability(O object, C context);
}
