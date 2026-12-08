package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Store side of the default attributes: key the supplier by the registry holder when Thaumaturge adds its attributes
 * (that happens after registration, so the {@link DeferredHolder} is bound by then).
 */
@Mixin(AttributeSupplier.Builder.class)
abstract class AttributeSupplierBuilderDeferredHolderMixin {
    @ModifyVariable(method = {"add(Lnet/minecraft/core/Holder;)Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;",
            "add(Lnet/minecraft/core/Holder;D)Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;"}, at = @At("HEAD"), argsOnly = true)
    private Holder<Attribute> thaumaturge$unwrapAttribute(Holder<Attribute> attribute) {
        return DeferredHolder.unwrap(attribute);
    }
}
