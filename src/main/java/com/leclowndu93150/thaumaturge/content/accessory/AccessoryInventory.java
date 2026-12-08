package com.leclowndu93150.thaumaturge.content.accessory;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The worn accessories of one entity. Stored as a synced, persistent attachment; every mutation through the
 * {@link Container} interface ends in {@link #setChanged()}, which lets {@link Accessories} resync the attachment and
 * react to equip/unequip changes.
 */
public final class AccessoryInventory implements Container {
    public static final Codec<AccessoryInventory> CODEC = ItemStack.OPTIONAL_CODEC.listOf().xmap(AccessoryInventory::new, AccessoryInventory::asList);
    public static final StreamCodec<RegistryFriendlyByteBuf, AccessoryInventory> STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()).map(AccessoryInventory::new,
            AccessoryInventory::asList);

    private final NonNullList<ItemStack> stacks = NonNullList.withSize(AccessorySlot.COUNT, ItemStack.EMPTY);
    /** What the inventory held after the last processed change; used to detect unequips. */
    private final ItemStack[] lastSeen = new ItemStack[AccessorySlot.COUNT];
    private @Nullable LivingEntity owner;

    public AccessoryInventory() {
        java.util.Arrays.fill(lastSeen, ItemStack.EMPTY);
    }

    private AccessoryInventory(List<ItemStack> list) {
        this();
        for (int i = 0; i < Math.min(list.size(), AccessorySlot.COUNT); i++) {
            stacks.set(i, list.get(i));
            lastSeen[i] = list.get(i).copy();
        }
    }

    private List<ItemStack> asList() {
        return new ArrayList<>(stacks);
    }

    void setOwner(LivingEntity owner) {
        this.owner = owner;
    }

    public @Nullable LivingEntity owner() {
        return owner;
    }

    ItemStack lastSeen(int slot) {
        return lastSeen[slot];
    }

    void markSeen(int slot, ItemStack stack) {
        lastSeen[slot] = stack.copy();
    }

    @Override
    public int getContainerSize() {
        return AccessorySlot.COUNT;
    }

    @Override
    public boolean isEmpty() {
        return stacks.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return stacks.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = stacks.get(slot).split(count);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = stacks.get(slot);
        stacks.set(slot, ItemStack.EMPTY);
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        stacks.set(slot, stack);
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return AccessorySlot.values()[slot].accepts(stack);
    }

    @Override
    public void setChanged() {
        if (owner != null) {
            Accessories.onContentsChanged(owner, this);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return owner == null || owner == player;
    }

    @Override
    public void clearContent() {
        stacks.replaceAll(stack -> ItemStack.EMPTY);
        setChanged();
    }
}
