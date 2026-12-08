package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.access;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.TransferPreconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import java.util.Objects;

/** Item access to one index of a handler; leftovers of insertions go to the rest of the handler. */
public class HandlerItemAccess implements ItemAccess {
    protected final ResourceHandler<ItemResource> handler;
    protected final int index;

    public HandlerItemAccess(ResourceHandler<ItemResource> handler, int index) {
        Objects.checkIndex(index, handler.size());
        this.handler = handler;
        this.index = index;
    }

    @Override
    public ItemResource getResource() {
        return handler.getResource(index);
    }

    @Override
    public int getAmount() {
        return handler.getAmountAsInt(index);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int inserted = handler.insert(index, resource, amount, transaction);
        if (inserted < amount) {
            inserted += handler.insert(resource, amount - inserted, transaction);
        }
        return inserted;
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        return handler.extract(index, resource, amount, transaction);
    }
}
