package com.leclowndu93150.thaumaturge.platform.neoforge.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.Resource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.ResourceStack;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.util.Mth;
import net.minecraft.world.level.redstone.Redstone;
import org.jspecify.annotations.Nullable;

/** Helpers for working with {@link ResourceHandler}s. */
public final class ResourceHandlerUtil {
    private ResourceHandlerUtil() {}

    public static boolean isEmpty(Resource resource, int amount) {
        return amount <= 0 || resource.isEmpty();
    }

    public static boolean isEmpty(ResourceHandler<? extends Resource> handler) {
        int size = handler.size();
        for (int i = 0; i < size; i++) {
            if (handler.getAmountAsLong(i) > 0) {
                return false;
            }
        }
        return true;
    }

    public static <T extends Resource> boolean isFull(ResourceHandler<T> handler) {
        int size = handler.size();
        for (int i = 0; i < size; i++) {
            if (handler.getAmountAsLong(i) < handler.getCapacityAsLong(i, handler.getResource(i))) {
                return false;
            }
        }
        return true;
    }

    public static <T extends Resource> boolean isValid(ResourceHandler<T> handler, T resource) {
        TransferPreconditions.checkNonEmpty(resource);
        int size = handler.size();
        for (int i = 0; i < size; i++) {
            if (handler.isValid(i, resource)) {
                return true;
            }
        }
        return false;
    }

    public static <T extends Resource> int getRedstoneSignalFromResourceHandler(ResourceHandler<T> handler) {
        float proportion = 0.0F;
        int samples = 0;
        int size = handler.size();
        for (int index = 0; index < size; ++index) {
            long fill = handler.getAmountAsLong(index);
            if (fill > 0) {
                long capacity = handler.getCapacityAsLong(index, handler.getResource(index));
                if (capacity > 0) {
                    proportion += Math.min(1.0F, (float) fill / capacity);
                    samples++;
                }
            }
        }
        if (samples == 0) {
            return Redstone.SIGNAL_NONE;
        }
        return Mth.lerpDiscrete(proportion / samples, Redstone.SIGNAL_NONE, Redstone.SIGNAL_MAX);
    }

    public static <T extends Resource> int insertStacking(@Nullable ResourceHandler<T> handler, T resource, int amount, @Nullable TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (handler == null || amount == 0)
            return 0;
        try (Transaction tx = Transaction.open(transaction)) {
            int inserted = 0;
            int size = handler.size();
            for (int index = 0; index < size && inserted < amount; index++) {
                if (!handler.getResource(index).isEmpty()) {
                    inserted += handler.insert(index, resource, amount - inserted, tx);
                }
            }
            for (int index = 0; index < size && inserted < amount; index++) {
                if (handler.getResource(index).isEmpty()) {
                    inserted += handler.insert(index, resource, amount - inserted, tx);
                }
            }
            tx.commit();
            return inserted;
        }
    }

    public static <T extends Resource> @Nullable ResourceStack<T> extractFirst(@Nullable ResourceHandler<T> handler, Predicate<T> filter, int amount, @Nullable TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (handler == null || amount == 0)
            return null;
        T resource = findExtractableResource(handler, filter, transaction);
        if (resource == null)
            return null;
        try (var tx = Transaction.open(transaction)) {
            int extracted = handler.extract(resource, amount, tx);
            if (extracted > 0) {
                tx.commit();
                return new ResourceStack<>(resource, extracted);
            }
            return null;
        }
    }

    public static <T extends Resource> int move(@Nullable ResourceHandler<T> from, @Nullable ResourceHandler<T> to, Predicate<T> filter, int amount, @Nullable TransactionContext transaction) {
        return moveInternal(from, to, filter, amount, false, transaction);
    }

    public static <T extends Resource> int moveStacking(@Nullable ResourceHandler<T> from, @Nullable ResourceHandler<T> to, Predicate<T> filter, int amount, @Nullable TransactionContext transaction) {
        return moveInternal(from, to, filter, amount, true, transaction);
    }

    private static <T extends Resource> int moveInternal(@Nullable ResourceHandler<T> from, @Nullable ResourceHandler<T> to, Predicate<T> filter, int amount, boolean stacking, @Nullable TransactionContext transaction) {
        Objects.requireNonNull(filter, "Filter may not be null");
        TransferPreconditions.checkNonNegative(amount);
        if (from == null || to == null || amount == 0)
            return 0;
        try (Transaction sub = Transaction.open(transaction)) {
            int totalMoved = 0;
            int size = from.size();
            for (int index = 0; index < size; ++index) {
                T fromResource = from.getResource(index);
                if (fromResource.isEmpty() || !filter.test(fromResource))
                    continue;
                int maxExtracted;
                try (Transaction simulated = Transaction.open(sub)) {
                    maxExtracted = from.extract(index, fromResource, amount - totalMoved, simulated);
                }
                if (maxExtracted == 0)
                    continue;
                try (Transaction transfer = Transaction.open(sub)) {
                    int inserted = stacking ? insertStacking(to, fromResource, maxExtracted, transfer) : to.insert(fromResource, maxExtracted, transfer);
                    if (inserted != from.extract(index, fromResource, inserted, transfer))
                        continue;
                    totalMoved += inserted;
                    transfer.commit();
                    if (totalMoved >= amount)
                        break;
                }
            }
            sub.commit();
            return totalMoved;
        } catch (Exception e) {
            throw report(e, "Moving resources between resource handlers", from, to, filter, amount, transaction);
        }
    }

    public static <T extends Resource> @Nullable ResourceStack<T> moveFirst(@Nullable ResourceHandler<T> from, @Nullable ResourceHandler<T> to, Predicate<T> filter, int amount, @Nullable TransactionContext transaction) {
        return moveFirstInternal(from, to, filter, amount, false, transaction);
    }

    public static <T extends Resource> @Nullable ResourceStack<T> moveFirstStacking(@Nullable ResourceHandler<T> from, @Nullable ResourceHandler<T> to, Predicate<T> filter, int amount, @Nullable TransactionContext transaction) {
        return moveFirstInternal(from, to, filter, amount, true, transaction);
    }

    private static <T extends Resource> @Nullable ResourceStack<T> moveFirstInternal(@Nullable ResourceHandler<T> from, @Nullable ResourceHandler<T> to, Predicate<T> filter, int amount, boolean stacking, @Nullable TransactionContext transaction) {
        Objects.requireNonNull(filter, "Filter may not be null");
        TransferPreconditions.checkNonNegative(amount);
        if (from == null || to == null || amount == 0)
            return null;
        try {
            int totalMoved = 0;
            T selected = null;
            int size = from.size();
            for (int index = 0; index < size; ++index) {
                T fromResource = from.getResource(index);
                if (selected == null && (fromResource.isEmpty() || !filter.test(fromResource)) || selected != null && !selected.equals(fromResource)) {
                    continue;
                }
                int extracted;
                try (Transaction simulated = Transaction.open(transaction)) {
                    extracted = from.extract(index, fromResource, amount - totalMoved, simulated);
                }
                if (extracted == 0)
                    continue;
                try (Transaction transfer = Transaction.open(transaction)) {
                    int inserted = stacking ? insertStacking(to, fromResource, extracted, transfer) : to.insert(fromResource, extracted, transfer);
                    if (inserted == 0)
                        continue;
                    if (inserted != from.extract(index, fromResource, inserted, transfer))
                        continue;
                    totalMoved += inserted;
                    transfer.commit();
                    selected = fromResource;
                    if (totalMoved >= amount)
                        break;
                }
            }
            return totalMoved > 0 ? new ResourceStack<>(selected, totalMoved) : null;
        } catch (Exception e) {
            throw report(e, "Moving resources between storages", from, to, filter, amount, transaction);
        }
    }

    private static ReportedException report(Exception e, String title, Object from, Object to, Object filter, int amount, @Nullable TransactionContext transaction) {
        CrashReport report = CrashReport.forThrowable(e, title);
        report.addCategory("Move details").setDetail("Input", from::toString).setDetail("Output", to::toString).setDetail("Filter", filter::toString).setDetail("Amount", amount)
                .setDetail("Transaction", String.valueOf(transaction));
        return new ReportedException(report);
    }

    public static <T extends Resource> boolean contains(ResourceHandler<T> handler, T resource) {
        return indexOf(handler, resource) != -1;
    }

    public static <T extends Resource> int indexOf(ResourceHandler<T> handler, T resource) {
        TransferPreconditions.checkNonEmpty(resource);
        int size = handler.size();
        for (int index = 0; index < size; index++) {
            if (resource.equals(handler.getResource(index)))
                return index;
        }
        return -1;
    }

    public static <T extends Resource> @Nullable T findExtractableResource(ResourceHandler<T> handler, Predicate<T> filter, @Nullable TransactionContext transaction) {
        try (Transaction temp = Transaction.open(transaction)) {
            int size = handler.size();
            for (int index = 0; index < size; index++) {
                T resource = handler.getResource(index);
                if (!resource.isEmpty() && filter.test(resource) && handler.extract(index, resource, handler.getAmountAsInt(index), temp) > 0) {
                    return resource;
                }
            }
            return null;
        }
    }
}
