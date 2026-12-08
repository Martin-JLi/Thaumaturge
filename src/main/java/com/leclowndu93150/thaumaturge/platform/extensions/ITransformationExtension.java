package com.leclowndu93150.thaumaturge.platform.extensions;

import com.mojang.math.Transformation;

/** Subset of NeoForge's {@code ITransformationExtension}, injected into {@link Transformation}. */
public interface ITransformationExtension {
    default boolean isIdentity() {
        return this.equals(Transformation.IDENTITY);
    }
}
