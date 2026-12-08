package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import org.jspecify.annotations.Nullable;

/** An attribute whose value is either 0 (disabled) or 1 (enabled). */
public class BooleanAttribute extends Attribute {
    public BooleanAttribute(String descriptionId, boolean defaultValue) {
        super(descriptionId, defaultValue ? 1 : 0);
    }

    @Override
    public double sanitizeValue(double value) {
        if (Double.isNaN(value)) {
            return 0;
        }
        return value > 0 ? 1 : 0;
    }

    /** NeoForge's tooltip value formatting (needs an attribute tooltip hook to be shown). */
    public MutableComponent toValueComponent(@Nullable Operation op, double value) {
        if (op == null) {
            return Component.translatable("neoforge.value.boolean." + (value > 0 ? "enabled" : "disabled"));
        } else if (op == Operation.ADD_VALUE && value > 0) {
            return Component.translatable("neoforge.value.boolean.enable");
        } else if (op == Operation.ADD_MULTIPLIED_TOTAL && (int) value == -1) {
            return Component.translatable("neoforge.value.boolean.disable");
        }
        return Component.translatable("neoforge.value.boolean.invalid");
    }
}
