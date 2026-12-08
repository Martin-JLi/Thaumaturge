package com.leclowndu93150.thaumaturge.platform.mixin.events.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.EntityJoinLevelEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.LevelEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void thaumaturge$levelLoad(CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new LevelEvent.Load((ClientLevel) (Object) this));
    }

    @WrapOperation(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;commonTick()V"))
    private void thaumaturge$entityTickPre(Entity entity, Operation<Void> original, @Share("tickCanceled") LocalBooleanRef canceled) {
        canceled.set(EventHooks.fireEntityTickPre(entity).isCanceled());
        if (!canceled.get()) {
            original.call(entity);
        }
    }

    @WrapOperation(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private void thaumaturge$entityTickPost(Entity entity, Operation<Void> original, @Share("tickCanceled") LocalBooleanRef canceled) {
        if (!canceled.get()) {
            original.call(entity);
            EventHooks.fireEntityTickPost(entity);
        }
    }

    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$entityJoinLevel(Entity entity, CallbackInfo ci) {
        if (NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(entity, (ClientLevel) (Object) this)).isCanceled()) {
            ci.cancel();
        }
    }
}
