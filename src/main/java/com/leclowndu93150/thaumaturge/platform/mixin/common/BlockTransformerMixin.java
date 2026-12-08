package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.FuelAndStrippingBridge;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** neoforge:strippables data map entries take precedence over the vanilla axe transformer (NeoForge 26.1 behaviour). */
@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {
    @Inject(method = "transformBlock", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$strippables(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = FuelAndStrippingBridge.tryStrip((BlockTransformer) (Object) this, context);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
