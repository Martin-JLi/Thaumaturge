package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.TransferPreconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fluid.FluidResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.Resource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant;
import org.jspecify.annotations.Nullable;

/**
 * Exposes a Fabric {@link Storage} as a NeoForge {@link ResourceHandler}. Slotted storages map slot {@code i} to index
 * {@code i}; other storages expose their views (as returned by {@link Storage#iterator()}) as indices.
 *
 * <p>Differences from a native handler:
 * <ul>
 * <li>Fabric fluid amounts (droplets) are converted to millibuckets; transfers only move whole millibuckets, so amounts
 * that are not a multiple of 81 droplets (e.g. a 1/3-bucket bottle) are rounded down or rejected.</li>
 * <li>{@link #isValid} only reports whether the storage supports insertion, since Fabric has no per-slot validity
 * query.</li>
 * <li>Index-based insertion into a non-slotted storage only works for views that are themselves storages.</li>
 * </ul>
 */
public final class StorageResourceHandler<T extends Resource, V extends TransferVariant<?>> implements ResourceHandler<T> {
    private final Storage<V> storage;
    private final ResourceKind<T, V> kind;

    private StorageResourceHandler(Storage<V> storage, ResourceKind<T, V> kind) {
        this.storage = storage;
        this.kind = kind;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Resource, V extends TransferVariant<?>> ResourceHandler<T> of(Storage<V> storage, ResourceKind<T, V> kind) {
        Objects.requireNonNull(storage);
        if (storage instanceof ResourceHandlerStorage<?, ?> wrapper && wrapper.kind() == kind) {
            return (ResourceHandler<T>) wrapper.handler();
        }
        return new StorageResourceHandler<>(storage, kind);
    }

    public static @Nullable ResourceHandler<ItemResource> ofItems(@Nullable Storage<ItemVariant> storage) {
        return storage == null ? null : of(storage, ResourceKind.ITEM);
    }

    public static @Nullable ResourceHandler<FluidResource> ofFluids(@Nullable Storage<FluidVariant> storage) {
        return storage == null ? null : of(storage, ResourceKind.FLUID);
    }

    public Storage<V> storage() {
        return storage;
    }

    public ResourceKind<T, V> kind() {
        return kind;
    }

    private List<StorageView<V>> views() {
        List<StorageView<V>> views = new ArrayList<>();
        for (StorageView<V> view : storage) {
            views.add(view);
        }
        return views;
    }

    private StorageView<V> view(int index) {
        if (storage instanceof SlottedStorage<V> slotted) {
            Objects.checkIndex(index, slotted.getSlotCount());
            return slotted.getSlot(index);
        }
        List<StorageView<V>> views = views();
        Objects.checkIndex(index, views.size());
        return views.get(index);
    }

    @Override
    public int size() {
        if (storage instanceof SlottedStorage<V> slotted) {
            return slotted.getSlotCount();
        }
        int size = 0;
        for (StorageView<V> ignored : storage) {
            size++;
        }
        return size;
    }

    @Override
    public T getResource(int index) {
        return kind.fromVariant(view(index).getResource());
    }

    @Override
    public long getAmountAsLong(int index) {
        return kind.toNeoAmount(view(index).getAmount());
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        return kind.toNeoAmount(view(index).getCapacity());
    }

    @Override
    public boolean isValid(int index, T resource) {
        Objects.checkIndex(index, size());
        return storage.supportsInsertion();
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (view(index) instanceof Storage<?> target) {
            @SuppressWarnings("unchecked")
            Storage<V> typed = (Storage<V>) target;
            return transfer(typed::insert, resource, amount, transaction);
        }
        return 0;
    }

    @Override
    public int insert(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return transfer(storage::insert, resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return transfer(view(index)::extract, resource, amount, transaction);
    }

    @Override
    public int extract(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return transfer(storage::extract, resource, amount, transaction);
    }

    private int transfer(Operation<V> operation, T resource, int amount, TransactionContext transaction) {
        if (amount == 0)
            return 0;
        V variant = kind.toVariant(resource);
        var fabricTransaction = Transaction.fabric(transaction);
        long scale = kind.scale();
        long requested = kind.toFabricAmount(amount);
        if (scale == 1) {
            return (int) operation.apply(variant, requested, fabricTransaction);
        }
        long moved;
        try (var nested = fabricTransaction.openNested()) {
            moved = operation.apply(variant, requested, nested);
            if (moved % scale == 0) {
                nested.commit();
                return (int) (moved / scale);
            }
        }
        // Retry with whole NeoForge units only.
        long whole = moved / scale * scale;
        if (whole == 0)
            return 0;
        try (var nested = fabricTransaction.openNested()) {
            if (operation.apply(variant, whole, nested) == whole) {
                nested.commit();
                return (int) (whole / scale);
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return "StorageResourceHandler[" + storage + "]";
    }

    @FunctionalInterface
    private interface Operation<V> {
        long apply(V variant, long maxAmount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction);
    }
}
