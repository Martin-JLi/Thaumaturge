package com.leclowndu93150.thaumaturge.mixin.client.renderer.entity.layers;

import com.leclowndu93150.thaumaturge.client.equipment.ArmorTrimColors;
import com.leclowndu93150.thaumaturge.client.equipment.ArmorTrimSpriteKey;
import com.leclowndu93150.thaumaturge.client.equipment.ArmorTrimSprites;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
    @Unique
    private static final String RENDER_LAYERS = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V";

    @Unique
    private PalettedTextureManager thaumaturge$palettedTextures;

    @Unique
    private Function<ArmorTrimSpriteKey, Optional<Identifier>> thaumaturge$armorTrimTextures;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void thaumaturge$bindArmorTrimTextures(EquipmentAssetManager equipmentAssets, PalettedTextureManager palettedTextures, CallbackInfo ci) {
        thaumaturge$palettedTextures = palettedTextures;
        thaumaturge$armorTrimTextures = Util.memoize(ArmorTrimSprites::find);
    }

    /** Swaps in the equipment's own trim pattern texture (painted with the material's palette) when it ships one. */
    @WrapOperation(method = RENDER_LAYERS, at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 1))
    private Object thaumaturge$armorTrimTexture(Function<Object, Object> lookup, Object key, Operation<Object> original, @Local ArmorTrim trim, @Local(argsOnly = true) ResourceKey<EquipmentAsset> equipmentAssetId) {
        Optional<Identifier> custom = thaumaturge$armorTrimTextures.apply(new ArmorTrimSpriteKey(trim, equipmentAssetId));
        if (custom.isPresent()) {
            return thaumaturge$palettedTextures.getOrPrepare(custom.get(), trim.material().value().paletteId());
        }
        return original.call(lookup, key);
    }

    @ModifyArg(method = RENDER_LAYERS, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V", ordinal = 1), index = 6)
    private int thaumaturge$armorTrimTint(int color, @Local ArmorTrim trim) {
        return ArmorTrimColors.of(trim.material());
    }
}
