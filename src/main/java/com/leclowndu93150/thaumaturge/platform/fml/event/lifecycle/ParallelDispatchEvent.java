package com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.slf4j.Logger;

/**
 * Lifecycle event whose {@link #enqueueWork} tasks run on the main thread after all listeners finished, as on
 * NeoForge. Post with {@link #dispatch}.
 */
public abstract class ParallelDispatchEvent extends Event implements IModBusEvent {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final List<Runnable> work = new ArrayList<>();
    private boolean dispatching;

    protected ParallelDispatchEvent() {}

    public CompletableFuture<Void> enqueueWork(Runnable runnable) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        if (!dispatching) {
            // Posted without dispatch(): run right away rather than never.
            runnable.run();
            future.complete(null);
            return future;
        }
        synchronized (work) {
            work.add(() -> {
                try {
                    runnable.run();
                    future.complete(null);
                } catch (Throwable t) {
                    future.completeExceptionally(t);
                    throw t;
                }
            });
        }
        return future;
    }

    public <T> CompletableFuture<T> enqueueWork(Supplier<T> supplier) {
        CompletableFuture<T> future = new CompletableFuture<>();
        enqueueWork(() -> future.complete(supplier.get()));
        return future;
    }

    /** Posts the event on the mod bus and then runs all enqueued work in order. */
    public static <T extends ParallelDispatchEvent> T dispatch(T event) {
        ParallelDispatchEvent base = event;
        base.dispatching = true;
        try {
            ModLoader.postEvent(event);
        } finally {
            base.dispatching = false;
        }
        List<Runnable> tasks;
        synchronized (base.work) {
            tasks = List.copyOf(base.work);
            base.work.clear();
        }
        for (Runnable task : tasks) {
            try {
                task.run();
            } catch (Throwable t) {
                LOGGER.error("Enqueued work of {} failed", event.getClass().getSimpleName(), t);
                throw t;
            }
        }
        return event;
    }
}
