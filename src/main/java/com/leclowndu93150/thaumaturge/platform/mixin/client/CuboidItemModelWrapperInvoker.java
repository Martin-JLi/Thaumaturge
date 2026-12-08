package com.leclowndu93150.thaumaturge.platform.mixin.client;

import java.util.List;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CuboidItemModelWrapper.class)
public interface CuboidItemModelWrapperInvoker {
    @Invoker("<init>")
    static CuboidItemModelWrapper thaumaturge$create(List<ItemTintSource> tints, QuadCollection quads, ModelRenderProperties properties, Matrix4fc transformation) {
        throw new AssertionError();
    }
}
