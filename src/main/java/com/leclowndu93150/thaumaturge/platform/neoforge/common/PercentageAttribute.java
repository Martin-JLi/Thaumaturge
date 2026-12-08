package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import java.text.DecimalFormat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.jspecify.annotations.Nullable;

/** A ranged attribute displayed as a percentage, as NeoForge's PercentageAttribute. */
public class PercentageAttribute extends RangedAttribute {
    private static final DecimalFormat FORMAT = new DecimalFormat("#.##");
    protected final double scaleFactor;

    public PercentageAttribute(String descriptionId, double defaultValue, double min, double max, double scaleFactor) {
        super(descriptionId, defaultValue, min, max);
        this.scaleFactor = scaleFactor;
    }

    public PercentageAttribute(String descriptionId, double defaultValue, double min, double max) {
        this(descriptionId, defaultValue, min, max, 100);
    }

    /** NeoForge's tooltip value formatting (needs an attribute tooltip hook to be shown). */
    public MutableComponent toValueComponent(@Nullable Operation op, double value) {
        if (op == null || op == Operation.ADD_VALUE) {
            return Component.translatable("neoforge.value.percent", FORMAT.format(value * scaleFactor));
        }
        return Component.translatable("neoforge.value.percent", FORMAT.format(value * 100));
    }
}
