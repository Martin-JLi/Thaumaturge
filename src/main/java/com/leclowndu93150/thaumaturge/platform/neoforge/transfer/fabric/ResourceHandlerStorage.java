package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fluid.FluidResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.Resource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * Exposes a NeoForge {@link ResourceHandler} as a Fabric {@link SlottedStorage}: every handler index becomes a slot.
 * Fabric transactions are passed to the handler as their NeoForge view ({@link Transaction#of}), so the handler's
 * journals take part in the caller's transaction.
 */
public final class ResourceHandlerStorage<T extends Resource, V extends TransferVariant<?>> implements SlottedStorage<V> {
    private final ResourceHandler<T> handler;
    private final ResourceKind<T, V> kind;

    private ResourceHandlerStorage(ResourceHandler<T> handler, ResourceKind<T, V> kind) {
        this.handler = handler;
        this.kind = kind;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Resource, V extends TransferVariant<?>> Storage<V> of(ResourceHandler<T> handler, ResourceKind<T, V> kind) {
        Objects.requireNonNull(handler);
        if (handler instanceof StorageResourceHandler<?, ?> wrapper && wrapper.kind() == kind) {
            return (Storage<V>) wrapper.storage();
        }
        return new ResourceHandlerStorage<>(handler, kind);
    }

    public static @Nullable Storage<ItemVariant> ofItems(@Nullable ResourceHandler<ItemResource> handler) {
        return handler == null ? null : of(handler, ResourceKind.ITEM);
    }

    public static @Nullable Storage<FluidVariant> ofFluids(@Nullable ResourceHandler<FluidResource> handler) {
        return handler == null ? null : of(handler, ResourceKind.FLUID);
    }

    public ResourceHandler<T> handler() {
        return handler;
    }

    public ResourceKind<T, V> kind() {
        return kind;
    }

    @Override
    public long insert(V resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        int amount = kind.toNeoAmountInt(maxAmount);
        if (amount == 0)
            return 0;
        return kind.toFabricAmount(handler.insert(kind.fromVariant(resource), amount, Transaction.of(transaction)));
    }

    @Override
    public long extract(V resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        int amount = kind.toNeoAmountInt(maxAmount);
        if (amount == 0)
            return 0;
        return kind.toFabricAmount(handler.extract(kind.fromVariant(resource), amount, Transaction.of(transaction)));
    }

    @Override
    public int getSlotCount() {
        return handler.size();
    }

    @Override
    public SingleSlotStorage<V> getSlot(int slot) {
        Objects.checkIndex(slot, handler.size());
        return new Slot(slot);
    }

    @Override
    public Iterator<StorageView<V>> iterator() {
        return new Iterator<>() {
            private final int size = handler.size();
            private int next = 0;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public StorageView<V> next() {
                if (!hasNext())
                    throw new NoSuchElementException();
                return new Slot(next++);
            }
        };
    }

    @Override
    public String toString() {
        return "ResourceHandlerStorage[" + handler + "]";
    }

    private final class Slot implements SingleSlotStorage<V> {
        private final int index;

        private Slot(int index) {
            this.index = index;
        }

        @Override
        public long insert(V resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            int amount = kind.toNeoAmountInt(maxAmount);
            if (amount == 0)
                return 0;
            return kind.toFabricAmount(handler.insert(index, kind.fromVariant(resource), amount, Transaction.of(transaction)));
        }

        @Override
        public long extract(V resource, long maxAmount, TransactionContext transaction) {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            int amount = kind.toNeoAmountInt(maxAmount);
            if (amount == 0)
                return 0;
            return kind.toFabricAmount(handler.extract(index, kind.fromVariant(resource), amount, Transaction.of(transaction)));
        }

        @Override
        public boolean isResourceBlank() {
            return handler.getResource(index).isEmpty();
        }

        @Override
        public V getResource() {
            return kind.toVariant(handler.getResource(index));
        }

        @Override
        public long getAmount() {
            return kind.toFabricAmount(handler.getAmountAsLong(index));
        }

        @Override
        public long getCapacity() {
            return kind.toFabricAmount(handler.getCapacityAsLong(index, handler.getResource(index)));
        }

        @Override
        public String toString() {
            return "ResourceHandlerStorage.Slot[" + handler + "#" + index + "]";
        }
    }
}
