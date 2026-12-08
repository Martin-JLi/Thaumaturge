package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.lookup.v1.entity.EntityApiLookup;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;

/** Entity capability, backed by a Fabric {@link EntityApiLookup} (see {@link BlockCapability} for the provider model). */
public final class EntityCapability<T, C extends @Nullable Object> extends BaseCapability<T, C> {
    private static final Map<Identifier, EntityCapability<?, ?>> REGISTRY = new LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T, C extends @Nullable Object> EntityCapability<T, C> create(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        return (EntityCapability<T, C>) getOrCreate(REGISTRY, name, typeClass, contextClass, () -> new EntityCapability<>(name, typeClass, contextClass));
    }

    @SuppressWarnings("unchecked")
    public static <T> EntityCapability<T, @Nullable Void> createVoid(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, (Class<Void>) void.class);
    }

    public static <T> EntityCapability<T, @Nullable Direction> createSided(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    public static List<EntityCapability<?, ?>> getAll() {
        synchronized (REGISTRY) {
            return List.copyOf(REGISTRY.values());
        }
    }

    private final EntityApiLookup<T, C> lookup;
    private final Map<EntityType<?>, List<ICapabilityProvider<Entity, C, T>>> providers = new IdentityHashMap<>();

    private EntityCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        super(name, typeClass, contextClass);
        this.lookup = EntityApiLookup.get(name, typeClass, contextClass);
    }

    public EntityApiLookup<T, C> lookup() {
        return lookup;
    }

    void addProvider(EntityType<?> type, ICapabilityProvider<Entity, C, T> provider) {
        providers.computeIfAbsent(type, t -> {
            List<ICapabilityProvider<Entity, C, T>> list = new ArrayList<>();
            lookup.registerForTypes((entity, context) -> {
                for (ICapabilityProvider<Entity, C, T> p : list) {
                    T result = p.getCapability(entity, context);
                    if (result != null)
                        return result;
                }
                return null;
            }, t);
            return list;
        }).add(provider);
    }

    boolean hasProviders(EntityType<?> type) {
        return providers.containsKey(type);
    }

    public @Nullable T getCapability(Entity entity, C context) {
        return lookup.find(entity, context);
    }
}
