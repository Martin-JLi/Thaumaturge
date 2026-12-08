package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NeoForge patches every projectile's hit call site with {@code EventHooks.onProjectileImpact}; all of them funnel into
 * {@link Projectile#hitTargetOrDeflectSelf}, so the event is fired there. A cancelled impact behaves as "no hit, no deflection".
 */
@Mixin(Projectile.class)
abstract class ProjectileMixin {
    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$projectileImpact(HitResult hitResult, CallbackInfoReturnable<ProjectileDeflection> cir) {
        if (hitResult.getType() != HitResult.Type.MISS && EventHooks.onProjectileImpact((Projectile) (Object) this, hitResult)) {
            cir.setReturnValue(ProjectileDeflection.NONE);
        }
    }
}
