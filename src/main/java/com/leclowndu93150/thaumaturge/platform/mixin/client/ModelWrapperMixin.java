package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.AdditionalPropertiesProvider;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.ExtendedUnbakedGeometry;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Passes the hierarchy's additional properties to {@link ExtendedUnbakedGeometry}, replacing NeoForge's
 * {@code ModelDiscovery.ModelWrapper} patch: the top geometry is wrapped so that vanilla's 4-argument bake call reaches
 * the 5-argument overload with {@link AdditionalPropertiesProvider#findTopAdditionalProperties(ResolvedModel)}.
 */
@Mixin(targets = "net.minecraft.client.resources.model.ModelDiscovery$ModelWrapper")
abstract class ModelWrapperMixin {
    @Inject(method = "getTopGeometry", at = @At("RETURN"), cancellable = true)
    private void thaumaturge$extendedGeometry(CallbackInfoReturnable<UnbakedGeometry> cir) {
        if (cir.getReturnValue() instanceof ExtendedUnbakedGeometry extended) {
            ResolvedModel self = (ResolvedModel) this;
            cir.setReturnValue((textureSlots, baker, state, name) -> extended.bake(textureSlots, baker, state, name, AdditionalPropertiesProvider.findTopAdditionalProperties(self)));
        }
    }
}
