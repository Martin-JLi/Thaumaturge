package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

/** NeoForge patch method on {@link DyeColor}: the {@code c:dyes/<color>} item tag (NeoForge {@code Tags.Items.DYES_*}). */
public interface IDyeColorExtension {
    default TagKey<Item> getTag() {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "dyes/" + ((DyeColor) this).getSerializedName()));
    }
}
