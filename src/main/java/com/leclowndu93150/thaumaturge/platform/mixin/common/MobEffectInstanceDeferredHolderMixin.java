package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stores the registry holder rather than a {@link DeferredHolder} in every new effect instance, since
 * {@code LivingEntity} keys its active-effect map by {@link MobEffectInstance#getEffect()}.
 */
@Mixin(MobEffectInstance.class)
abstract class MobEffectInstanceDeferredHolderMixin {
    @Shadow
    @Final
    @Mutable
    private Holder<MobEffect> effect;

    // Every holder-taking constructor chains into this one; the copy constructor copies an already-unwrapped holder.
    @Inject(method = "<init>(Lnet/minecraft/core/Holder;IIZZZLnet/minecraft/world/effect/MobEffectInstance;)V", at = @At("TAIL"))
    private void thaumaturge$unwrapStoredEffect(Holder<MobEffect> holder, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon, @Nullable MobEffectInstance hiddenEffect, CallbackInfo ci) {
        this.effect = DeferredHolder.unwrap(this.effect);
    }

    @ModifyVariable(method = "is", at = @At("HEAD"), argsOnly = true)
    private Holder<MobEffect> thaumaturge$unwrapIs(Holder<MobEffect> holder) {
        return DeferredHolder.unwrap(holder);
    }
}
