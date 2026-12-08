package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public abstract class BaseCapability<T, C extends @Nullable Object> {
    private final Identifier name;
    private final Class<T> typeClass;
    private final Class<C> contextClass;

    protected BaseCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        this.name = name;
        this.typeClass = typeClass;
        this.contextClass = contextClass;
    }

    public final Identifier name() {
        return name;
    }

    public final Class<T> typeClass() {
        return typeClass;
    }

    public final Class<C> contextClass() {
        return contextClass;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + name + "]";
    }

    @SuppressWarnings("unchecked")
    static <K extends BaseCapability<?, ?>> K getOrCreate(java.util.Map<Identifier, K> registry, Identifier name, Class<?> typeClass, Class<?> contextClass, java.util.function.Supplier<K> factory) {
        synchronized (registry) {
            K existing = registry.get(name);
            if (existing != null) {
                if (existing.typeClass() != typeClass || existing.contextClass() != contextClass) {
                    throw new IllegalArgumentException("Capability " + name + " already exists with different type or context class: " + existing.typeClass() + ", " + existing.contextClass());
                }
                return existing;
            }
            K created = factory.get();
            registry.put(name, created);
            return created;
        }
    }
}
