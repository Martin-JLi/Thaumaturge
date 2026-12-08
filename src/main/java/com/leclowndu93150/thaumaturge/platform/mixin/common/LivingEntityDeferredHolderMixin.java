package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The active-effect map is keyed by the registry holder (identity hash); unwrap {@link DeferredHolder} lookups such as
 * {@code hasEffect(TTMobEffects.X)} so they match effects that arrived over the network or from a save.
 */
@Mixin(LivingEntity.class)
abstract class LivingEntityDeferredHolderMixin {
    @ModifyVariable(method = {"hasEffect", "getEffect", "getEffectBlendFactor", "removeEffectNoUpdate", "removeEffect"}, at = @At("HEAD"), argsOnly = true)
    private Holder<MobEffect> thaumaturge$unwrapEffect(Holder<MobEffect> effect) {
        return DeferredHolder.unwrap(effect);
    }
}
