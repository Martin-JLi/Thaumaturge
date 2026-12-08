package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge-style transaction, implemented as a view over a Fabric transfer-API transaction.
 *
 * <p>Both APIs share one transaction stack per thread: a NeoForge transaction at depth {@code n} <em>is</em> the Fabric
 * transaction at nesting depth {@code n}. Therefore Thaumaturge handlers can take part in transactions opened by other
 * Fabric mods (see {@link #of(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext)}), Fabric storages can
 * be used inside transactions opened by Thaumaturge (see {@link #fabric()}), and aborting either one rolls back both
 * sides. Opening a root transaction while any transaction (NeoForge or Fabric) is open throws, as on both loaders.
 *
 * <p>Root-commit callbacks ({@link SnapshotJournal#onRootCommit}) run after the root transaction is fully closed, exactly
 * like NeoForge, also when the root transaction was opened by Fabric code.
 */
public final class Transaction implements AutoCloseable, TransactionContext {
    private static final ThreadLocal<List<@Nullable Transaction>> VIEWS = ThreadLocal.withInitial(ArrayList::new);

    private final net.fabricmc.fabric.api.transfer.v1.transaction.Transaction fabric;
    private final int depth;

    private Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction fabric, int depth) {
        this.fabric = fabric;
        this.depth = depth;
    }

    /**
     * Opens a new root transaction.
     *
     * @throws IllegalStateException if a transaction is already open on the current thread
     */
    public static Transaction openRoot() {
        if (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.isOpen()) {
            throw new IllegalStateException("A root transaction is already active on thread " + Thread.currentThread().getName() + ".");
        }
        return of(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter());
    }

    /** Opens a nested transaction if {@code parent} is non-null, or a root transaction otherwise. */
    public static Transaction open(@Nullable TransactionContext parent) {
        if (parent == null) {
            return openRoot();
        }
        return of(((Transaction) parent).fabric.openNested());
    }

    /** {@return the current lifecycle of the transaction system on this thread} */
    public static Lifecycle getLifecycle() {
        if (TransactionBridge.isProcessingRootCommits() && !net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.isOpen()) {
            return Lifecycle.ROOT_CLOSING;
        }
        return switch (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getLifecycle()) {
            case NONE -> Lifecycle.NONE;
            case OPEN -> Lifecycle.OPEN;
            case CLOSING -> Lifecycle.CLOSING;
            case OUTER_CLOSING -> Lifecycle.ROOT_CLOSING;
        };
    }

    /**
     * {@return the innermost open transaction on this thread, or {@code null} if there is none}
     *
     * @deprecated as in NeoForge, prefer passing transactions explicitly
     */
    @Deprecated
    public static @Nullable TransactionContext getCurrentOpenedTransaction() {
        if (!net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.isOpen()) {
            return null;
        }
        if (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getLifecycle() != net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.Lifecycle.OPEN) {
            throw new IllegalStateException("`getCurrentOpenedTransaction()` cannot be called while a transaction is closing.");
        }
        var current = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getCurrentUnsafe();
        return current == null ? null : of(current);
    }

    /**
     * {@return the NeoForge view of a Fabric transaction} Repeated calls for the same Fabric transaction return the same
     * object.
     */
    public static Transaction of(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabricContext) {
        int depth = fabricContext.nestingDepth();
        var fabricTransaction = fabricContext.getOpenTransaction(depth);
        List<@Nullable Transaction> views = VIEWS.get();
        while (views.size() <= depth) {
            views.add(null);
        }
        Transaction view = views.get(depth);
        if (view == null || view.fabric != fabricTransaction) {
            view = new Transaction(fabricTransaction, depth);
            views.set(depth, view);
        }
        return view;
    }

    /** {@return the Fabric transaction backing a NeoForge transaction context} */
    public static net.fabricmc.fabric.api.transfer.v1.transaction.Transaction fabric(TransactionContext context) {
        return ((Transaction) context).fabric;
    }

    /** {@return the Fabric transaction backing this transaction} */
    public net.fabricmc.fabric.api.transfer.v1.transaction.Transaction fabric() {
        return fabric;
    }

    /** Closes this transaction, keeping all changes. */
    public void commit() {
        fabric.commit();
    }

    /** Closes this transaction and reverts its changes, unless it was already committed. */
    @Override
    public void close() {
        fabric.close();
    }

    @Override
    public int depth() {
        return depth;
    }

    @Override
    public String toString() {
        return "Transaction[depth=%d, fabric=%s]".formatted(depth, fabric);
    }

    public enum Lifecycle {
        NONE, OPEN, CLOSING, ROOT_CLOSING
    }
}
