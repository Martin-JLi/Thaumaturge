package com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

public record NotCondition(ICondition value) implements ICondition {
    public static final MapCodec<NotCondition> CODEC = RecordCodecBuilder
            .mapCodec(i -> i.group(Codec.lazyInitialized(() -> ICondition.CODEC).fieldOf("value").forGetter(NotCondition::value)).apply(i, NotCondition::new));

    @Override
    public boolean test(IContext context) {
        return !value.test(context);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    @Override
    public ResourceCondition toFabric() {
        return ResourceConditions.not(value.toFabric());
    }
}
