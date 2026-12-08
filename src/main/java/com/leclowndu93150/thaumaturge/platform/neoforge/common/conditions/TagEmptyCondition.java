package com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** True when the tag is missing or empty. Fabric equivalent: {@code not(tags_populated)}. */
public record TagEmptyCondition<T>(TagKey<T> tag) implements ICondition {
    public static final MapCodec<TagEmptyCondition<Item>> CODEC = RecordCodecBuilder
            .mapCodec(i -> i.group(Identifier.CODEC.fieldOf("tag").forGetter(c -> c.tag().location())).apply(i, id -> new TagEmptyCondition<>(TagKey.create(Registries.ITEM, id))));

    @Override
    public boolean test(IContext context) {
        return !context.isTagLoaded(tag);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ResourceCondition toFabric() {
        return ResourceConditions.not(ResourceConditions.tagsPopulated(tag.registry(), tag));
    }
}
