package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Item capability, backed by a Fabric {@link ItemApiLookup} (see {@link BlockCapability} for the provider model). */
public final class ItemCapability<T, C extends @Nullable Object> extends BaseCapability<T, C> {
    private static final Map<Identifier, ItemCapability<?, ?>> REGISTRY = new LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T, C extends @Nullable Object> ItemCapability<T, C> create(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        return (ItemCapability<T, C>) getOrCreate(REGISTRY, name, typeClass, contextClass, () -> new ItemCapability<>(name, typeClass, contextClass));
    }

    @SuppressWarnings("unchecked")
    public static <T> ItemCapability<T, @Nullable Void> createVoid(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, (Class<Void>) void.class);
    }

    public static List<ItemCapability<?, ?>> getAll() {
        synchronized (REGISTRY) {
            return List.copyOf(REGISTRY.values());
        }
    }

    private final ItemApiLookup<T, C> lookup;
    private final Map<Item, List<ICapabilityProvider<ItemStack, C, T>>> providers = new IdentityHashMap<>();

    private ItemCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        super(name, typeClass, contextClass);
        this.lookup = ItemApiLookup.get(name, typeClass, contextClass);
    }

    public ItemApiLookup<T, C> lookup() {
        return lookup;
    }

    void addProvider(Item item, ICapabilityProvider<ItemStack, C, T> provider) {
        providers.computeIfAbsent(item, i -> {
            List<ICapabilityProvider<ItemStack, C, T>> list = new ArrayList<>();
            lookup.registerForItems((stack, context) -> {
                for (ICapabilityProvider<ItemStack, C, T> p : list) {
                    T result = p.getCapability(stack, context);
                    if (result != null)
                        return result;
                }
                return null;
            }, i);
            return list;
        }).add(provider);
    }

    boolean hasProviders(Item item) {
        return providers.containsKey(item);
    }

    public @Nullable T getCapability(ItemStack stack, C context) {
        if (stack.isEmpty()) {
            return null;
        }
        return lookup.find(stack, context);
    }
}
