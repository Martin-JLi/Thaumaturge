package com.leclowndu93150.thaumaturge.platform.bus;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.bus.api.EventPriority;
import com.leclowndu93150.thaumaturge.platform.bus.api.ICancellableEvent;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Minimal reimplementation of the NeoForge event bus semantics used by Thaumaturge. */
public final class EventBus implements IEventBus {
    private record Listener(EventPriority priority, boolean receiveCanceled, long order, Consumer<Event> handler) {
    }

    private static long nextOrder;
    private final String name;
    private final Predicate<Class<?>> accepts;
    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();
    private final Map<Class<?>, Listener[]> resolved = new ConcurrentHashMap<>();

    public EventBus(String name, Predicate<Class<?>> accepts) {
        this.name = name;
        this.accepts = accepts;
    }

    public boolean accepts(Class<?> eventType) {
        return accepts.test(eventType);
    }

    @Override
    public void register(Object target) {
        boolean isClass = target instanceof Class<?>;
        Class<?> type = isClass ? (Class<?>) target : target.getClass();
        for (Method method : type.getDeclaredMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || Modifier.isStatic(method.getModifiers()) != isClass) {
                continue;
            }
            registerMethod(isClass ? null : target, method, annotation);
        }
    }

    /** Registers a single annotated method. */
    public void registerMethod(Object instance, Method method, SubscribeEvent annotation) {
        if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
            throw new IllegalArgumentException("Invalid @SubscribeEvent method " + method);
        }
        @SuppressWarnings("unchecked")
        Class<Event> eventType = (Class<Event>) method.getParameterTypes()[0];
        try {
            method.setAccessible(true);
            MethodHandle handle = MethodHandles.lookup().unreflect(method);
            MethodHandle bound = instance == null ? handle : handle.bindTo(instance);
            addListener(annotation.priority(), annotation.receiveCanceled(), eventType, event -> {
                try {
                    bound.invoke(event);
                } catch (RuntimeException | Error e) {
                    throw e;
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }
            });
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot access " + method, e);
        }
    }

    @Override
    public <T extends Event> void addListener(Class<T> eventType, Consumer<T> listener) {
        addListener(EventPriority.NORMAL, false, eventType, listener);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, Class<T> eventType, Consumer<T> listener) {
        addListener(priority, false, eventType, listener);
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType, Consumer<T> listener) {
        listeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(new Listener(priority, receiveCanceled, nextOrder++, (Consumer<Event>) listener));
        resolved.clear();
    }

    @Override
    public <T extends Event> T post(T event) {
        Listener[] chain = resolved.computeIfAbsent(event.getClass(), this::resolve);
        boolean cancellable = event instanceof ICancellableEvent;
        for (Listener listener : chain) {
            if (cancellable && !listener.receiveCanceled() && ((ICancellableEvent) event).isCanceled()) {
                continue;
            }
            listener.handler().accept(event);
        }
        return event;
    }

    public boolean hasListeners(Class<? extends Event> type) {
        return resolved.computeIfAbsent(type, this::resolve).length > 0;
    }

    private Listener[] resolve(Class<?> type) {
        List<Listener> all = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            List<Listener> list = listeners.get(c);
            if (list != null) {
                all.addAll(list);
            }
            for (Class<?> itf : c.getInterfaces()) {
                List<Listener> l = listeners.get(itf);
                if (l != null) {
                    all.addAll(l);
                }
            }
        }
        all.sort(Comparator.comparing(Listener::priority).thenComparingLong(Listener::order));
        return all.toArray(Listener[]::new);
    }

    @Override
    public String toString() {
        return "EventBus[" + name + "]";
    }
}
