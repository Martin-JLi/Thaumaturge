package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.common.IClientItemExtensions;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** {@link IClientItemExtensions} armor model and layer tint hooks, as in NeoForge's EquipmentLayerRenderer patch. */
@Mixin(EquipmentLayerRenderer.class)
abstract class EquipmentLayerRendererMixin {
    private static final String RENDER_LAYERS = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V";

    @ModifyVariable(method = RENDER_LAYERS, at = @At("HEAD"), argsOnly = true)
    private Model<?> thaumaturge$armorModel(Model<?> model, @Local(argsOnly = true) EquipmentClientInfo.LayerType layerType, @Local(argsOnly = true) ItemStack itemStack) {
        return IClientItemExtensions.of(itemStack).getGenericArmorModel(itemStack, layerType, model);
    }

    @WrapOperation(method = RENDER_LAYERS, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;getColorForLayer(Lnet/minecraft/client/resources/model/EquipmentClientInfo$Layer;I)I"))
    private int thaumaturge$layerTint(EquipmentClientInfo.Layer layer, int dyeColor, Operation<Integer> original, @Local(argsOnly = true) ItemStack itemStack, @Local List<EquipmentClientInfo.Layer> layers) {
        return IClientItemExtensions.of(itemStack).getArmorLayerTintColor(itemStack, layer, layers.indexOf(layer), dyeColor);
    }
}
