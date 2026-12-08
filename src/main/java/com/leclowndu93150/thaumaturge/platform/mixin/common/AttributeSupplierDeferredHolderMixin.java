package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Lookup side of the per-entity-type default attributes; see {@link AttributeMapDeferredHolderMixin}. */
@Mixin(AttributeSupplier.class)
abstract class AttributeSupplierDeferredHolderMixin {
    @ModifyVariable(method = {"getAttributeInstance", "createInstance", "hasAttribute", "hasModifier"}, at = @At("HEAD"), argsOnly = true)
    private Holder<Attribute> thaumaturge$unwrapAttribute(Holder<Attribute> attribute) {
        return DeferredHolder.unwrap(attribute);
    }
}
