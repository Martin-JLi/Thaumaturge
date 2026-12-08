package com.leclowndu93150.thaumaturge.platform.neoforge.registries;

import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.event.registry.FabricRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;

/**
 * Fabric implementation of NeoForge's DeferredRegister. Entries are registered into the vanilla registry as soon as
 * {@link #register(IEventBus)} is called (or earlier, on demand, when a holder is dereferenced).
 */
public class DeferredRegister<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final Map<DeferredHolder<T, ? extends T>, Supplier<? extends T>> entries = new LinkedHashMap<>();
    private final List<DeferredHolder<T, ? extends T>> entryView = new ArrayList<>();
    private final Map<Identifier, Identifier> aliases = new LinkedHashMap<>();
    private @Nullable Registry<T> customRegistry;
    private boolean registered;

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = Objects.requireNonNull(registryKey);
        this.namespace = Objects.requireNonNull(namespace);
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        return new DeferredRegister<>(key, namespace);
    }

    public static <B> DeferredRegister<B> create(Identifier registryName, String modid) {
        return new DeferredRegister<>(ResourceKey.createRegistryKey(registryName), modid);
    }

    public static Items createItems(String modid) {
        return new Items(modid);
    }

    public static Blocks createBlocks(String modid) {
        return new Blocks(modid);
    }

    public static DataComponents createDataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String modid) {
        return new DataComponents(registryKey, modid);
    }

    public static Entities createEntities(String modid) {
        return new Entities(modid);
    }

    public <I extends T> DeferredHolder<T, I> register(final String name, final Supplier<? extends I> sup) {
        return register(name, key -> sup.get());
    }

    public <I extends T> DeferredHolder<T, I> register(final String name, final Function<Identifier, ? extends I> func) {
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        @SuppressWarnings("unchecked")
        ResourceKey<T> key = ResourceKey.create((ResourceKey<? extends Registry<T>>) registryKey, id);
        DeferredHolder<T, I> holder = createHolder(key);
        Supplier<I> sup = () -> func.apply(id);
        if (entries.putIfAbsent(holder, sup) != null) {
            throw new IllegalArgumentException("Duplicate registration " + name);
        }
        entryView.add(holder);
        holder.pendingRegistration = () -> registerEntry(holder, sup);
        if (registered) {
            registerEntry(holder, sup);
        }
        return holder;
    }

    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<T> key) {
        return DeferredHolder.create(key);
    }

    @SuppressWarnings("unchecked")
    private Registry<T> registry() {
        if (customRegistry != null) {
            return customRegistry;
        }
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
        if (registry == null) {
            registry = (Registry<T>) NeoForgeRegistries.byKey(registryKey);
        }
        if (registry == null) {
            throw new IllegalStateException("Unknown registry " + registryKey.identifier());
        }
        return registry;
    }

    private <I extends T> void registerEntry(DeferredHolder<T, I> holder, Supplier<I> sup) {
        if (holder.isBoundInternal()) {
            return;
        }
        holder.pendingRegistration = null;
        Registry<T> registry = registry();
        T value = sup.get();
        Holder.Reference<T> ref = Registry.registerForHolder(registry, holder.getKey(), value);
        holder.bind(ref);
        RegistrationHooks.onRegister(registryKey, holder.getKey().identifier(), value);
    }

    public Registry<T> makeRegistry(final Consumer<RegistryBuilder<T>> consumer) {
        @SuppressWarnings("unchecked")
        RegistryBuilder<T> builder = new RegistryBuilder<>((ResourceKey<Registry<T>>) registryKey);
        consumer.accept(builder);
        customRegistry = builder.create();
        return customRegistry;
    }

    public Supplier<Registry<T>> getRegistry() {
        return this::registry;
    }

    public TagKey<T> createTagKey(String path) {
        return createTagKey(Identifier.fromNamespaceAndPath(namespace, path));
    }

    @SuppressWarnings("unchecked")
    public TagKey<T> createTagKey(Identifier location) {
        return TagKey.create((ResourceKey<? extends Registry<T>>) registryKey, location);
    }

    public void addAlias(Identifier from, Identifier to) {
        aliases.put(from, to);
        if (registered) {
            applyAlias(from, to);
        }
    }

    private void applyAlias(Identifier from, Identifier to) {
        if (registry() instanceof FabricRegistry fabric) {
            fabric.addAlias(from, to);
        }
    }

    public void register(IEventBus bus) {
        if (registered) {
            throw new IllegalStateException("DeferredRegister already registered: " + registryKey.identifier());
        }
        registered = true;
        for (Map.Entry<DeferredHolder<T, ? extends T>, Supplier<? extends T>> e : entries.entrySet()) {
            @SuppressWarnings("unchecked")
            DeferredHolder<T, T> holder = (DeferredHolder<T, T>) e.getKey();
            @SuppressWarnings("unchecked")
            Supplier<T> sup = (Supplier<T>) e.getValue();
            registerEntry(holder, sup);
        }
        aliases.forEach(this::applyAlias);
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(entryView);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return registryKey;
    }

    public Identifier getRegistryName() {
        return registryKey.identifier();
    }

    public String getNamespace() {
        return namespace;
    }

    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(Registries.BLOCK, namespace);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <B extends Block> DeferredBlock<B> register(String name, Function<Identifier, ? extends B> func) {
            return (DeferredBlock<B>) super.register(name, func);
        }

        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
            return register(name, key -> sup.get());
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, Supplier<BlockBehaviour.Properties> properties) {
            return register(name, key -> func.apply(properties.get().setId(ResourceKey.create(Registries.BLOCK, key))));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, UnaryOperator<BlockBehaviour.Properties> properties) {
            return registerBlock(name, func, () -> properties.apply(BlockBehaviour.Properties.of()));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func) {
            return registerBlock(name, func, BlockBehaviour.Properties::of);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, Supplier<BlockBehaviour.Properties> properties) {
            return registerBlock(name, Block::new, properties);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, UnaryOperator<BlockBehaviour.Properties> properties) {
            return registerBlock(name, Block::new, properties);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name) {
            return registerBlock(name, Block::new);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected <I extends Block> DeferredHolder<Block, I> createHolder(ResourceKey<Block> key) {
            return (DeferredHolder<Block, I>) DeferredBlock.createBlock(key);
        }
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(Registries.ITEM, namespace);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends Item> DeferredItem<I> register(String name, Function<Identifier, ? extends I> func) {
            return (DeferredItem<I>) super.register(name, func);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
            return register(name, key -> sup.get());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Supplier<Item.Properties> properties) {
            return register(name, key -> new BlockItem(block.get(), properties.get().setId(ResourceKey.create(Registries.ITEM, key)).useBlockDescriptionPrefix()));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, UnaryOperator<Item.Properties> properties) {
            return registerSimpleBlockItem(name, block, () -> properties.apply(new Item.Properties()));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return registerSimpleBlockItem(name, block, Item.Properties::new);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, Supplier<Item.Properties> properties) {
            return registerSimpleBlockItem(block.unwrapKey().orElseThrow().identifier().getPath(), block::value, properties);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, UnaryOperator<Item.Properties> properties) {
            return registerSimpleBlockItem(block, () -> properties.apply(new Item.Properties()));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block) {
            return registerSimpleBlockItem(block, Item.Properties::new);
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Supplier<Item.Properties> properties) {
            return register(name, key -> func.apply(properties.get().setId(ResourceKey.create(Registries.ITEM, key))));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, UnaryOperator<Item.Properties> properties) {
            return registerItem(name, func, () -> properties.apply(new Item.Properties()));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
            return registerItem(name, func, Item.Properties::new);
        }

        public DeferredItem<Item> registerSimpleItem(String name, Supplier<Item.Properties> properties) {
            return registerItem(name, Item::new, properties);
        }

        public DeferredItem<Item> registerSimpleItem(String name, UnaryOperator<Item.Properties> properties) {
            return registerItem(name, Item::new, properties);
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return registerItem(name, Item::new);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected <I extends Item> DeferredHolder<Item, I> createHolder(ResourceKey<Item> key) {
            return (DeferredHolder<Item, I>) DeferredItem.createItem(key);
        }
    }

    public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
        protected DataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String namespace) {
            super(registryKey, namespace);
        }

        public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<D>> builder) {
            return this.register(name, () -> builder.apply(DataComponentType.builder()).build());
        }
    }

    public static class Entities extends DeferredRegister<EntityType<?>> {
        protected Entities(String namespace) {
            super(Registries.ENTITY_TYPE, namespace);
        }

        public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory, MobCategory category) {
            return registerEntityType(name, factory, category, UnaryOperator.identity());
        }

        public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory, MobCategory category, UnaryOperator<EntityType.Builder<E>> builder) {
            return register(name, key -> builder.apply(EntityType.Builder.of(factory, category)).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
        }
    }
}
