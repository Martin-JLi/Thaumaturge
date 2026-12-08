package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.TransferPreconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.SnapshotJournal;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Item handler over the equipment slots of one type of a living entity (NeoForge's LivingEntityEquipmentWrapper). */
public final class EquipmentResourceHandler implements ResourceHandler<ItemResource> {
    private final LivingEntity entity;
    private final List<SlotJournal> slots = new ArrayList<>();

    public EquipmentResourceHandler(LivingEntity entity, EquipmentSlot.Type type) {
        this.entity = entity;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == type) {
                slots.add(new SlotJournal(slot));
            }
        }
        slots.sort((a, b) -> Integer.compare(a.slot.getIndex(), b.slot.getIndex()));
    }

    @Override
    public int size() {
        return slots.size();
    }

    private SlotJournal slot(int index) {
        Objects.checkIndex(index, slots.size());
        return slots.get(index);
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(slot(index).get());
    }

    @Override
    public long getAmountAsLong(int index) {
        return slot(index).get().getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        SlotJournal slot = slot(index);
        if (resource.isEmpty())
            return 64;
        return slot.isValid(resource) ? Math.min(resource.getMaxStackSize(), slot.slot.getType() == EquipmentSlot.Type.HAND ? 99 : 1) : 0;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return slot(index).isValid(resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        SlotJournal slot = slot(index);
        ItemStack current = slot.get();
        if ((current.isEmpty() || resource.matches(current)) && slot.isValid(resource)) {
            int inserted = (int) Math.min(amount, getCapacityAsLong(index, resource) - current.getCount());
            if (inserted > 0) {
                slot.updateSnapshots(transaction);
                slot.set(resource.toStack(current.getCount() + inserted));
                return inserted;
            }
        }
        return 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        SlotJournal slot = slot(index);
        ItemStack current = slot.get();
        if (resource.matches(current)) {
            int extracted = Math.min(amount, current.getCount());
            if (extracted > 0) {
                slot.updateSnapshots(transaction);
                slot.set(resource.toStack(current.getCount() - extracted));
                return extracted;
            }
        }
        return 0;
    }

    private final class SlotJournal extends SnapshotJournal<ItemStack> {
        private final EquipmentSlot slot;

        private SlotJournal(EquipmentSlot slot) {
            this.slot = slot;
        }

        ItemStack get() {
            return entity.getItemBySlot(slot);
        }

        void set(ItemStack stack) {
            entity.setItemSlot(slot, stack);
        }

        boolean isValid(ItemResource resource) {
            return slot.getType() == EquipmentSlot.Type.HAND || entity.isEquippableInSlot(resource.toStack(), slot);
        }

        @Override
        protected ItemStack createSnapshot() {
            return get().copy();
        }

        @Override
        protected void revertToSnapshot(ItemStack snapshot) {
            set(snapshot);
        }
    }
}
