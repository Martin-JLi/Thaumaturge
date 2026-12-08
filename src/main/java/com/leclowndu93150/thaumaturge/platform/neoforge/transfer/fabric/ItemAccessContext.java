package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.access.ItemAccess;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/**
 * Fabric {@link ContainerItemContext} backed by a NeoForge {@link ItemAccess}, so Fabric item APIs (e.g.
 * {@code FluidStorage.ITEM}) can be queried with a NeoForge access. The main slot's insert already includes the
 * access's overflow behaviour, so {@link #insertOverflow} accepts nothing more.
 */
public final class ItemAccessContext implements ContainerItemContext {
    private final ItemAccess access;
    private final SingleSlotStorage<ItemVariant> mainSlot = new MainSlot();

    private ItemAccessContext(ItemAccess access) {
        this.access = access;
    }

    public static ContainerItemContext of(ItemAccess access) {
        if (access instanceof ContextItemAccess contextAccess) {
            return contextAccess.context();
        }
        return new ItemAccessContext(access);
    }

    @Override
    public SingleSlotStorage<ItemVariant> getMainSlot() {
        return mainSlot;
    }

    @Override
    public long insertOverflow(ItemVariant itemVariant, long maxAmount, TransactionContext transactionContext) {
        StoragePreconditions.notBlankNotNegative(itemVariant, maxAmount);
        return 0;
    }

    @Override
    public List<SingleSlotStorage<ItemVariant>> getAdditionalSlots() {
        return List.of();
    }

    private final class MainSlot implements SingleSlotStorage<ItemVariant> {
        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            return access.insert(ItemResource.of(resource), (int) Math.min(maxAmount, Integer.MAX_VALUE), Transaction.of(transaction));
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            return access.extract(ItemResource.of(resource), (int) Math.min(maxAmount, Integer.MAX_VALUE), Transaction.of(transaction));
        }

        @Override
        public boolean isResourceBlank() {
            return access.getResource().isEmpty();
        }

        @Override
        public ItemVariant getResource() {
            return access.getResource().toVariant();
        }

        @Override
        public long getAmount() {
            return access.getAmount();
        }

        @Override
        public long getCapacity() {
            ItemResource resource = access.getResource();
            return resource.isEmpty() ? 64 : resource.getMaxStackSize();
        }
    }
}
