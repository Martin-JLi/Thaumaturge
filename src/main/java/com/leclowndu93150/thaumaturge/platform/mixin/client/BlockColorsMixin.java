package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.client.ClientEventBridge;
import net.minecraft.client.color.block.BlockColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Posts {@code RegisterColorHandlersEvent.BlockTintSources} for the default block colors, as NeoForge does. */
@Mixin(BlockColors.class)
abstract class BlockColorsMixin {
    @Inject(method = "createDefault", at = @At("RETURN"))
    private static void thaumaturge$registerBlockTints(CallbackInfoReturnable<BlockColors> cir) {
        ClientEventBridge.onBlockColorsCreated(cir.getReturnValue());
    }
}
