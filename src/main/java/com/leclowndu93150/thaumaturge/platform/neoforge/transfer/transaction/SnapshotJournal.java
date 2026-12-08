package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction;

import java.util.ArrayList;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext.Result;
import org.jspecify.annotations.Nullable;

/**
 * Journal that keeps snapshots of some state for every open transaction it takes part in, reverting to them when a
 * transaction is aborted. Same contract as NeoForge's {@code SnapshotJournal}; snapshots are tied to the shared
 * Fabric/NeoForge transaction stack (see {@link Transaction}).
 */
public abstract class SnapshotJournal<T extends @Nullable Object> {
    private static final Object NO_SNAPSHOT = new Object();

    private final ArrayList<Object> snapshots = new ArrayList<>();
    private final net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext.CloseCallback closeCallback = this::onClose;
    private int snapshotCount = 0;
    private @Nullable T originalState = null;
    private boolean rootCommitScheduled = false;

    /** {@return a new object containing a copy of this journal's current state} */
    protected abstract T createSnapshot();

    /** Rolls back to a state previously created by {@link #createSnapshot}. */
    protected abstract void revertToSnapshot(T snapshot);

    /** Signals that the snapshot will not be used anymore. */
    protected void releaseSnapshot(T snapshot) {}

    /**
     * Called after the root transaction has been committed, outside of any transaction, if this journal was modified.
     *
     * @param originalState the state before the first modification in the committed root transaction
     */
    protected void onRootCommit(T originalState) {}

    /** {@return whether this journal is part of any ongoing transaction} */
    public final boolean isInTransaction() {
        return snapshotCount > 0;
    }

    /** Makes sure a snapshot exists for the given transaction. Call before every modification of the journaled state. */
    public void updateSnapshots(TransactionContext transaction) {
        updateSnapshots(Transaction.fabric(transaction));
    }

    /** Same as {@link #updateSnapshots(TransactionContext)}, for a Fabric transaction. */
    public void updateSnapshots(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
        int depth = transaction.nestingDepth();
        snapshots.ensureCapacity(depth + 1);
        for (int i = snapshots.size(); i <= depth; i++) {
            snapshots.add(NO_SNAPSHOT);
        }
        if (snapshots.get(depth) == NO_SNAPSHOT) {
            // Registering the callback first validates that the transaction is open.
            transaction.addCloseCallback(closeCallback);
            snapshotCount++;
            snapshots.set(depth, createSnapshot());
        }
    }

    @SuppressWarnings("unchecked")
    private void onClose(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction, Result result) {
        int depth = transaction.nestingDepth();
        Object removed = snapshots.remove(depth);
        if (removed == NO_SNAPSHOT) {
            // createSnapshot threw after the callback was registered.
            snapshotCount--;
            return;
        }
        T snapshot = (T) removed;
        if (result.wasAborted()) {
            revertToSnapshot(snapshot);
            releaseSnapshot(snapshot);
            snapshotCount--;
        } else if (depth == 0) {
            if (!rootCommitScheduled) {
                rootCommitScheduled = true;
                originalState = snapshot;
                TransactionBridge.scheduleRootCommit(this);
            } else {
                // Already scheduled by a root transaction that a root-commit callback opened.
                releaseSnapshot(snapshot);
            }
            snapshotCount = 0;
        } else if (snapshots.get(depth - 1) == NO_SNAPSHOT) {
            snapshots.set(depth - 1, snapshot);
            transaction.getOpenTransaction(depth - 1).addCloseCallback(closeCallback);
        } else {
            releaseSnapshot(snapshot);
            snapshotCount--;
        }
    }

    @SuppressWarnings("unchecked")
    void callOnRootCommit() {
        T original = (T) originalState;
        originalState = null;
        rootCommitScheduled = false;
        onRootCommit(original);
        releaseSnapshot(original);
    }
}
