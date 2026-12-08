package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RenderLevelStageEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.BlockOutlineHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.RenderableSections;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.commands.RenderPass;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.profiling.Profiler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires the {@link RenderLevelStageEvent} stages at the points NeoForge's LevelRenderer patch fires them. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Shadow
    @Final
    private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;

    @Unique
    private void thaumaturge$post(String profile, RenderLevelStageEvent event) {
        Profiler.get().push(profile);
        NeoForge.EVENT_BUS.post(event);
        Profiler.get().pop();
    }

    @Unique
    private LevelRenderer thaumaturge$self() {
        return (LevelRenderer) (Object) this;
    }

    @ModifyArg(method = "addSkyPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
    private Runnable thaumaturge$afterSky(Runnable sky) {
        return () -> {
            sky.run();
            thaumaturge$post("neoforge_render_after_sky", new RenderLevelStageEvent.AfterSky(thaumaturge$self(), this.levelRenderState, null,
                    this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections)));
        };
    }

    @Inject(method = "executeSolid", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/textures/GpuSampler;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Z)V", shift = At.Shift.AFTER))
    private void thaumaturge$afterOpaqueBlocks(CallbackInfo ci, @Local(argsOnly = true) RenderPass renderPass) {
        thaumaturge$post("neoforge_render_after_opaque_blocks", new RenderLevelStageEvent.AfterOpaqueBlocks(thaumaturge$self(), this.levelRenderState, null,
                this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections), renderPass));
    }

    @Inject(method = "executeSolid", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeSolid(Lcom/mojang/renderpearl/api/commands/RenderPass;)V", shift = At.Shift.AFTER))
    private void thaumaturge$afterOpaqueFeatures(CallbackInfo ci, @Local(argsOnly = true) RenderPass renderPass) {
        thaumaturge$post("neoforge_render_after_opaque_features", new RenderLevelStageEvent.AfterOpaqueFeatures(thaumaturge$self(), this.levelRenderState, null,
                this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections), renderPass));
    }

    @Inject(method = "executeClassicTransparency", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeTranslucent(Lcom/mojang/renderpearl/api/commands/RenderPass;)V", shift = At.Shift.AFTER))
    private void thaumaturge$afterTranslucentFeatures(CallbackInfo ci, @Local(argsOnly = true) RenderPass renderPass) {
        thaumaturge$post("neoforge_render_after_translucent_features", new RenderLevelStageEvent.AfterTranslucentFeatures(thaumaturge$self(), this.levelRenderState, null,
                this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections), renderPass));
    }

    @Inject(method = "executeClassicTransparency", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/textures/GpuSampler;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Z)V", shift = At.Shift.AFTER))
    private void thaumaturge$afterTranslucentBlocks(CallbackInfo ci, @Local(argsOnly = true) RenderPass renderPass) {
        thaumaturge$post("neoforge_render_after_translucent_blocks", new RenderLevelStageEvent.AfterTranslucentBlocks(thaumaturge$self(), this.levelRenderState, null,
                this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections), renderPass));
    }

    @Inject(method = "executeClassicTransparency", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeTranslucentAfterTerrain(Lcom/mojang/renderpearl/api/commands/RenderPass;)V", shift = At.Shift.AFTER))
    private void thaumaturge$afterTranslucentParticles(CallbackInfo ci, @Local(argsOnly = true) RenderPass renderPass) {
        thaumaturge$post("neoforge_render_after_translucent_particles", new RenderLevelStageEvent.AfterTranslucentParticles(thaumaturge$self(), this.levelRenderState, null,
                this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections), renderPass));
    }

    @Inject(method = "executeClassicTransparency", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;render(Lnet/minecraft/client/renderer/state/level/WeatherRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;)V", shift = At.Shift.AFTER))
    private void thaumaturge$afterWeather(CallbackInfo ci, @Local(argsOnly = true) RenderPass renderPass) {
        thaumaturge$post("neoforge_render_after_weather", new RenderLevelStageEvent.AfterWeather(thaumaturge$self(), this.levelRenderState, null,
                this.levelRenderState.cameraRenderState.viewRotationMatrix, RenderableSections.wrap(this.visibleSections), renderPass));
    }

    @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$customBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState, CallbackInfo ci) {
        BlockOutlineRenderState state = levelRenderState.blockOutlineRenderState;
        if (state != null && BlockOutlineHooks.render(state, submitNodeCollector, poseStack, levelRenderState)) {
            ci.cancel();
        }
    }

    @Inject(method = "executeOit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;renderOit(Lnet/minecraft/client/renderer/oit/OitStage;Lnet/minecraft/client/renderer/state/level/WeatherRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;)V", shift = At.Shift.AFTER))
    private void thaumaturge$oitTranslucent(CallbackInfo ci, @Local OitStage stage, @Local RenderPass renderPass) {
        NeoForge.EVENT_BUS.post(new RenderLevelStageEvent.OitTranslucent(thaumaturge$self(), this.levelRenderState, stage, null, this.levelRenderState.cameraRenderState.viewRotationMatrix,
                RenderableSections.wrap(this.visibleSections), renderPass));
    }
}
