package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ViewportEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NeoForge fog hooks: fluid type fog color/render callbacks ({@link IClientFluidTypeExtensions}),
 * {@link ViewportEvent.ComputeFogColor} and {@link ViewportEvent.RenderFog}.
 */
@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Shadow
    @Final
    private static List<FogEnvironment> FOG_ENVIRONMENTS;

    @Shadow
    protected abstract FogType getFogType(Camera camera);

    @Inject(method = "computeFogColor", at = @At("TAIL"))
    private void thaumaturge$computeFogColor(Camera camera, float partialTicks, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f dest, CallbackInfo ci) {
        FluidState state = level.getFluidState(camera.blockPosition());
        if (camera.position().y < (double) ((float) camera.blockPosition().getY() + state.getHeight(level, camera.blockPosition()))) {
            IClientFluidTypeExtensions.of(state).modifyFogColor(camera, partialTicks, level, renderDistance, darkenWorldAmount, dest);
        }
        NeoForge.EVENT_BUS.post(new ViewportEvent.ComputeFogColor(camera, partialTicks, dest));
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void thaumaturge$setupFog(Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker, float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        FogData fog = cir.getReturnValue();
        FogType fogType = this.getFogType(camera);
        FogEnvironment chosen = null;
        for (FogEnvironment environment : FOG_ENVIRONMENTS) {
            if (environment.isApplicable(fogType, camera.entity())) {
                chosen = environment;
                break;
            }
        }
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float renderDistance = renderDistanceInChunks;
        FluidState state = level.getFluidState(camera.blockPosition());
        if (camera.position().y < (double) ((float) camera.blockPosition().getY() + state.getHeight(level, camera.blockPosition()))) {
            IClientFluidTypeExtensions.of(state).modifyFogRender(camera, chosen, renderDistance, partialTick, fog);
        }
        NeoForge.EVENT_BUS.post(new ViewportEvent.RenderFog(chosen, fogType, camera, partialTick, fog));
    }
}
