package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate.RenderStateExtensions;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies registered render state modifiers at the end of {@code createRenderState(Entity, float)}, as NeoForge does. */
@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private void thaumaturge$modifyRenderState(T entity, float partialTicks, CallbackInfoReturnable<S> cir) {
        RenderStateExtensions.onUpdateEntityRenderState((EntityRenderer<T, S>) (Object) this, entity, cir.getReturnValue());
    }
}
