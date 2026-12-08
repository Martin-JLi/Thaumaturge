package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RenderLevelStageEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.RenderableSections;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.profiling.Profiler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link RenderLevelStageEvent.AfterLevel} after the level is rendered and before the 3D HUD (hand). */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render3dHud(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/OptionsRenderState;Z)V"))
    private void thaumaturge$afterLevel(CallbackInfo ci) {
        Profiler.get().push("neoforge_render_after_level");
        LevelRenderer levelRenderer = this.minecraft.levelRenderer;
        LevelRenderState levelState = ((GameRenderer) (Object) this).gameRenderState().levelRenderState;
        NeoForge.EVENT_BUS
                .post(new RenderLevelStageEvent.AfterLevel(levelRenderer, levelState, null, levelState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(levelRenderer.visibleSections())));
        Profiler.get().pop();
    }
}
