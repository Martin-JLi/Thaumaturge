package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.energy;

import com.google.common.primitives.Ints;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;

/** Transactional energy storage (NeoForge transfer API). */
public interface EnergyHandler {
    long getAmountAsLong();

    default int getAmountAsInt() {
        return Ints.saturatedCast(getAmountAsLong());
    }

    long getCapacityAsLong();

    default int getCapacityAsInt() {
        return Ints.saturatedCast(getCapacityAsLong());
    }

    int insert(int amount, TransactionContext transaction);

    int extract(int amount, TransactionContext transaction);
}
