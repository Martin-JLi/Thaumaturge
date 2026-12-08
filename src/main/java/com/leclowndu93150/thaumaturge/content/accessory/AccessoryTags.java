package com.leclowndu93150.thaumaturge.content.accessory;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Item tags deciding which built-in accessory slot an item may be worn in (replaces the Curios slot tags). */
public final class AccessoryTags {
    public static final TagKey<Item> HEAD = tag("head");
    public static final TagKey<Item> NECKLACE = tag("necklace");
    public static final TagKey<Item> RING = tag("ring");
    public static final TagKey<Item> BELT = tag("belt");
    public static final TagKey<Item> CHARM = tag("charm");
    public static final TagKey<Item> BACK = tag("back");

    private AccessoryTags() {}

    private static TagKey<Item> tag(String slot) {
        return TagKey.create(Registries.ITEM, TTIds.rl("accessory/" + slot));
    }
}
