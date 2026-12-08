package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction;

import org.jspecify.annotations.Nullable;

/** Journal that runs a callback once the root transaction it took part in is committed. */
public final class RootCommitJournal extends SnapshotJournal<@Nullable Void> {
    private final Runnable rootCommitCallback;

    public RootCommitJournal(Runnable rootCommitCallback) {
        this.rootCommitCallback = rootCommitCallback;
    }

    @Override
    protected @Nullable Void createSnapshot() {
        return null;
    }

    @Override
    protected void revertToSnapshot(@Nullable Void snapshot) {}

    @Override
    protected void onRootCommit(@Nullable Void originalState) {
        rootCommitCallback.run();
    }
}
