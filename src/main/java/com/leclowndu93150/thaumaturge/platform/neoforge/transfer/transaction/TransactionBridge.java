package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction;

import java.util.ArrayDeque;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Root-commit queue for {@link SnapshotJournal}s. Fabric has no equivalent of NeoForge's root commit phase (Fabric's outer
 * close callbacks run while the outer transaction is still on the stack, so no transaction may be opened from them), so
 * a mixin on Fabric's transaction implementation calls {@link #afterFabricTransactionClosed()} right after a
 * transaction has been popped from the stack.
 */
@ApiStatus.Internal
public final class TransactionBridge {
    private static final ThreadLocal<State> STATE = ThreadLocal.withInitial(State::new);

    private TransactionBridge() {}

    static void scheduleRootCommit(SnapshotJournal<?> journal) {
        STATE.get().queue.add(journal);
    }

    static boolean isProcessingRootCommits() {
        return STATE.get().processing;
    }

    /** Called by the mixin after a Fabric transaction has been removed from the stack. */
    public static void afterFabricTransactionClosed() {
        if (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.isOpen()) {
            return;
        }
        State state = STATE.get();
        if (state.processing || state.queue.isEmpty()) {
            // Root commits scheduled from a root-commit callback are processed by the outer loop.
            return;
        }
        state.processing = true;
        @Nullable
        RuntimeException exception = null;
        try {
            while (!state.queue.isEmpty()) {
                SnapshotJournal<?> journal = state.queue.remove();
                try {
                    journal.callOnRootCommit();
                } catch (Exception e) {
                    if (exception == null) {
                        exception = new RuntimeException("Encountered an exception while invoking a journal's onRootCommit method.", e);
                    } else {
                        exception.addSuppressed(e);
                    }
                }
            }
        } finally {
            state.processing = false;
        }
        if (exception != null) {
            throw exception;
        }
    }

    private static final class State {
        final ArrayDeque<SnapshotJournal<?>> queue = new ArrayDeque<>();
        boolean processing;
    }
}
