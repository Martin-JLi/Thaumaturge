package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.EntityJoinLevelEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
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

    @Inject(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerExplosion;explode()I"), cancellable = true)
    private void thaumaturge$explosionStart(CallbackInfo ci, @Local ServerExplosion explosion) {
        if (EventHooks.onExplosionStart((ServerLevel) (Object) this, explosion)) {
            ci.cancel();
        }
    }

    @Inject(method = "addPlayer", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$playerJoinLevel(ServerPlayer player, CallbackInfo ci) {
        if (NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(player, (ServerLevel) (Object) this)).isCanceled()) {
            ci.cancel();
        }
    }
}
