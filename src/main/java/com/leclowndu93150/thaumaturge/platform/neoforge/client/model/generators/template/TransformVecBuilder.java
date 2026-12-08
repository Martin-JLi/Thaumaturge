/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package com.leclowndu93150.thaumaturge.platform.neoforge.client.model.generators.template;

import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class TransformVecBuilder {
    private Vector3f rotation = new Vector3f();
    private Vector3f translation = new Vector3f();
    private Vector3f scale = new Vector3f(1.0F, 1.0F, 1.0F);
    private Vector3f rightRotation = new Vector3f();

    TransformVecBuilder(ItemDisplayContext type) {
        // param unused for functional match
    }

    /**
     * Sets the rotation for this transformation.
     * <p>
     * This rotation is considered the "left rotation" when also using {@linkplain #rightRotation(float, float, float)}.
     */
    public TransformVecBuilder rotation(float x, float y, float z) {
        this.rotation = new Vector3f(x, y, z);
        return this;
    }

    /**
     * Sets the translation for this transformation.
     */
    public TransformVecBuilder translation(float x, float y, float z) {
        this.translation = new Vector3f(x, y, z);
        return this;
    }

    /**
     * Sets the scale for this transformation, scaling all axis by the same amount.
     *
     * @see #scale(float, float, float)
     */
    public TransformVecBuilder scale(float sc) {
        return scale(sc, sc, sc);
    }

    /**
     * Sets the scale for this transformation.
     */
    public TransformVecBuilder scale(float x, float y, float z) {
        this.scale = new Vector3f(x, y, z);
        return this;
    }

    /**
     * Sets the right rotation for this transformation.
     * <p>
     * To set the left rotation use {@linkplain #rotation(float, float, float)}.
     */
    public TransformVecBuilder rightRotation(float x, float y, float z) {
        this.rightRotation = new Vector3f(x, y, z);
        return this;
    }

    // Vanilla's ItemTransform has no right rotation (NeoForge patch), so a local value type is used for serialization.
    Transform build() {
        return new Transform(new Vector3f(rotation), new Vector3f(translation), new Vector3f(scale), new Vector3f(rightRotation));
    }

    record Transform(Vector3fc rotation, Vector3fc translation, Vector3fc scale, Vector3fc rightRotation) {
    }

    TransformVecBuilder copy() {
        TransformVecBuilder builder = new TransformVecBuilder(ItemDisplayContext.NONE);
        builder.rotation.set(this.rotation);
        builder.translation.set(this.translation);
        builder.scale.set(this.scale);
        builder.rightRotation.set(this.rightRotation);
        return builder;
    }
}
