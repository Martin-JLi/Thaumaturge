package com.leclowndu93150.thaumaturge.platform.neoforge.transfer;

import com.google.common.primitives.Ints;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.Resource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;

/**
 * An indexed, transactional container of resources (NeoForge transfer API). See
 * {@link com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.ResourceHandlerStorage} and
 * {@link com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.StorageResourceHandler} for the conversion to
 * and from Fabric storages.
 */
public interface ResourceHandler<T extends Resource> {
    int size();

    T getResource(int index);

    long getAmountAsLong(int index);

    default int getAmountAsInt(int index) {
        return Ints.saturatedCast(getAmountAsLong(index));
    }

    long getCapacityAsLong(int index, T resource);

    default int getCapacityAsInt(int index, T resource) {
        return Ints.saturatedCast(getCapacityAsLong(index, resource));
    }

    boolean isValid(int index, T resource);

    int insert(int index, T resource, int amount, TransactionContext transaction);

    default int insert(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int inserted = 0;
        int size = size();
        for (int index = 0; index < size; index++) {
            inserted += insert(index, resource, amount - inserted, transaction);
            if (inserted == amount)
                break;
        }
        return inserted;
    }

    int extract(int index, T resource, int amount, TransactionContext transaction);

    default int extract(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int extracted = 0;
        int size = size();
        for (int index = 0; index < size; index++) {
            extracted += extract(index, resource, amount - extracted, transaction);
            if (extracted == amount)
                break;
        }
        return extracted;
    }

    @SuppressWarnings("unchecked")
    static <T extends Resource> Class<ResourceHandler<T>> asClass() {
        return (Class<ResourceHandler<T>>) (Object) ResourceHandler.class;
    }
}
