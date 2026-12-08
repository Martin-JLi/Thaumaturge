package com.leclowndu93150.thaumaturge.mixin.client.renderer;

import com.leclowndu93150.thaumaturge.client.warp.EffectPostShaderHandler;
import java.util.List;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.3 rebuilds the requested post effects every frame (the single settable post effect is gone), so the warp effect
 * shaders are appended here after vanilla's own requests.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private List<Identifier> requestedPostEffects;

    @Inject(method = "update", at = @At("TAIL"))
    private void thaumaturge$requestEffectShader(CallbackInfo ci) {
        Identifier shader = EffectPostShaderHandler.activeShader();
        if (shader != null) {
            this.requestedPostEffects.add(shader);
        }
    }
}
