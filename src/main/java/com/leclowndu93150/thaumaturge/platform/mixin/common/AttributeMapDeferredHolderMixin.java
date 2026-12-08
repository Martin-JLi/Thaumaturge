package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The attribute map is keyed by the registry holder (identity hash); unwrap {@link DeferredHolder} lookups such as
 * {@code getAttribute(TTAttributes.VIS_DISCOUNT)} so they reach the same instance as synced or saved modifiers.
 */
@Mixin(AttributeMap.class)
abstract class AttributeMapDeferredHolderMixin {
    @ModifyVariable(method = {"getInstance", "hasAttribute", "hasModifier", "getValue", "getBaseValue", "getModifierValue", "resetBaseValue"}, at = @At("HEAD"), argsOnly = true)
    private Holder<Attribute> thaumaturge$unwrapAttribute(Holder<Attribute> attribute) {
        return DeferredHolder.unwrap(attribute);
    }
}
