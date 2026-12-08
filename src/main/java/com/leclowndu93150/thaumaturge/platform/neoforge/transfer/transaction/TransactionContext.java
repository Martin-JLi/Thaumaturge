package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction;

/**
 * A transaction that may be passed to resource handlers. Only {@link Transaction} implements it; use
 * {@link Transaction#open(TransactionContext)} to open a nested transaction.
 */
public sealed interface TransactionContext permits Transaction {
    /** {@return the depth of this transaction: 0 for a root transaction, 1 for its first nested transaction, ...} */
    int depth();
}
