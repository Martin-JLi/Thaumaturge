package com.leclowndu93150.thaumaturge.platform.neoforge.client.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import org.joml.Vector3f;

/**
 * Helpers for baking unbaked geometry. Only the subset used by Thaumaturge is provided on Fabric (the element/item-mask
 * baking helpers depend on NeoForge patches to {@code FaceBakery} and {@code ItemModelGenerator}).
 */
public final class UnbakedElementsHelper {
    private UnbakedElementsHelper() {}

    /** {@return a {@link ModelState} that combines the existing model state and the root transform} */
    public static ModelState composeRootTransformIntoModelState(ModelState modelState, Transformation rootTransform) {
        if (rootTransform.equals(Transformation.IDENTITY)) {
            return modelState;
        }
        // Move the origin of the root transform as if the negative corner were the block center to match the way the
        // ModelState transform is applied in the FaceBakery by moving the vertices to be centered on that corner
        rootTransform = RootTransformParser.applyOrigin(rootTransform, new Vector3f(-.5F, -.5F, -.5F));
        return new ComposedModelState(modelState, rootTransform);
    }
}
