package com.leclowndu93150.thaumaturge.platform.mixin.client;

import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EquipmentLayerRenderer.class)
public interface EquipmentLayerRendererInvoker {
    @Invoker("getColorForLayer")
    static int thaumaturge$getColorForLayer(EquipmentClientInfo.Layer layer, int dyeColor) {
        throw new AssertionError();
    }
}
