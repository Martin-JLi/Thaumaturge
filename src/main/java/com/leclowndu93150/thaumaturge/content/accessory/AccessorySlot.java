package com.leclowndu93150.thaumaturge.content.accessory;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** The fixed layout of the built-in accessory inventory: one entry per physical slot. */
public enum AccessorySlot {
    HEAD("head", AccessoryTags.HEAD), NECKLACE("necklace", AccessoryTags.NECKLACE), RING_1("ring", AccessoryTags.RING), RING_2("ring", AccessoryTags.RING), BELT("belt",
            AccessoryTags.BELT), CHARM("charm", AccessoryTags.CHARM), BACK("back", AccessoryTags.BACK);

    public static final int COUNT = values().length;

    private final String type;
    private final TagKey<Item> tag;
    private final Identifier modifierId;

    AccessorySlot(String type, TagKey<Item> tag) {
        this.type = type;
        this.tag = tag;
        this.modifierId = TTIds.rl("accessory/" + name().toLowerCase(java.util.Locale.ROOT));
    }

    public String type() {
        return type;
    }

    public boolean accepts(ItemStack stack) {
        return stack.is(tag);
    }

    /** Stable per-slot id for attribute modifiers granted by the item worn in this slot. */
    public Identifier modifierId() {
        return modifierId;
    }

    public Component displayName() {
        return Component.translatable("accessory_slot.thaumaturge." + type);
    }

    /** Sprite shown in the empty slot; only the head slot has a matching vanilla sprite. */
    public @Nullable Identifier emptyIcon() {
        return this == HEAD ? Identifier.withDefaultNamespace("container/slot/helmet") : null;
    }
}
