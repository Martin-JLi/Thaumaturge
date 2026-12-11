package com.leclowndu93150.thaumaturge.mixin.world.entity.ai.attributes;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raises vanilla's caps on armor (30) and armor toughness (20) so the doubled Thaumaturge armor keeps its full value. The 80% damage reduction limit in
 * CombatRules is unchanged: higher armor only keeps that 80% against bigger hits.
 */
@Mixin(RangedAttribute.class)
public abstract class RangedAttributeMixin {
    private static final double ARMOR_CAP = 60.0;
    private static final double TOUGHNESS_CAP = 40.0;

    @Shadow
    @Final
    @Mutable
    private double maxValue;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void thaumaturge$raiseArmorCaps(String descriptionId, double defaultValue, double minValue, double maxValue, CallbackInfo ci) {
        if ("attribute.name.armor".equals(descriptionId)) {
            this.maxValue = Math.max(maxValue, ARMOR_CAP);
        } else if ("attribute.name.armor_toughness".equals(descriptionId)) {
            this.maxValue = Math.max(maxValue, TOUGHNESS_CAP);
        }
    }
}
