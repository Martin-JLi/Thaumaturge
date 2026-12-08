package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import com.google.common.primitives.Ints;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.TransferPreconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.access.ItemAccess;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;

/** {@link ItemAccess} backed by a Fabric {@link ContainerItemContext}. */
public final class ContextItemAccess implements ItemAccess {
    private final ContainerItemContext context;

    public ContextItemAccess(ContainerItemContext context) {
        this.context = context;
    }

    public ContainerItemContext context() {
        return context;
    }

    @Override
    public ItemResource getResource() {
        return ItemResource.of(context.getItemVariant());
    }

    @Override
    public int getAmount() {
        return context.getItemVariant().isBlank() ? 0 : Ints.saturatedCast(context.getAmount());
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return (int) context.insert(resource.toVariant(), amount, Transaction.fabric(transaction));
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return (int) context.extract(resource.toVariant(), amount, Transaction.fabric(transaction));
    }
}
