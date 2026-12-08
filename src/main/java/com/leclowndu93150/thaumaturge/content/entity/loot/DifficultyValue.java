package com.leclowndu93150.thaumaturge.content.entity.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;

public record DifficultyValue(Map<Difficulty, Float> values, float fallback) implements ContextFloatProvider {
    public static final MapCodec<DifficultyValue> MAP_CODEC = RecordCodecBuilder
            .mapCodec(instance -> instance.group(Codec.unboundedMap(Difficulty.CODEC, Codec.FLOAT).fieldOf("values").forGetter(DifficultyValue::values),
                    Codec.FLOAT.optionalFieldOf("default", 0.0F).forGetter(DifficultyValue::fallback)).apply(instance, DifficultyValue::new));

    public static DifficultyValue of(Map<Difficulty, Float> values, float fallback) {
        return new DifficultyValue(values, fallback);
    }

    @Override
    public float getFloatUnsafe(LootContext context) {
        return values.getOrDefault(context.getLevel().getDifficulty(), fallback);
    }

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public MapCodec<DifficultyValue> codec() {
        return MAP_CODEC;
    }
}
