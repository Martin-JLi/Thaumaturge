package com.leclowndu93150.thaumaturge.platform.neoforge.registries;

import com.mojang.datafixers.util.Either;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

/**
 * A lazily-bound reference to a registry entry, mirroring NeoForge 26.3's DeferredHolder. Like NeoForge it extends
 * {@link Holder.Reference} (Holder is sealed) and delegates everything to the real registry holder once bound.
 * On Fabric the entry is registered eagerly by {@link DeferredRegister}; if it is dereferenced before that happens,
 * the pending registration is run on demand so cross-register dependencies resolve regardless of call order.
 * Equality with registry holders is key-based thanks to {@code HolderReferenceEqualityMixin}.
 */
public class DeferredHolder<R, T extends R> extends Holder.Reference<R> implements Supplier<T> {
    private final ResourceKey<R> deferredKey;
    private @Nullable Holder<R> holder;
    @Nullable
    Runnable pendingRegistration;

    @SuppressWarnings("unchecked")
    protected DeferredHolder(ResourceKey<R> key) {
        Objects.requireNonNull(key);
        Registry<R> registry = (Registry<R>) BuiltInRegistries.REGISTRY.getValue(key.registry());
        super(Holder.Reference.Type.STAND_ALONE, registry, key, null);
        this.deferredKey = key;
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registryKey, Identifier valueName) {
        return create(ResourceKey.create(registryKey, valueName));
    }

    public static <R, T extends R> DeferredHolder<R, T> create(Identifier registryName, Identifier valueName) {
        return create(ResourceKey.createRegistryKey(registryName), valueName);
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
        return new DeferredHolder<>(key);
    }

    @SuppressWarnings("unchecked")
    private @Nullable Registry<R> registry() {
        Registry<R> registry = (Registry<R>) BuiltInRegistries.REGISTRY.getValue(deferredKey.registry());
        return registry != null ? registry : (Registry<R>) NeoForgeRegistries.byKey(ResourceKey.createRegistryKey(deferredKey.registry()));
    }

    boolean isBoundInternal() {
        return holder != null;
    }

    void bind(Holder<R> holder) {
        this.holder = holder;
        this.pendingRegistration = null;
    }

    private @Nullable Holder<R> delegate(boolean required) {
        if (holder == null) {
            Runnable pending = pendingRegistration;
            if (pending != null) {
                pendingRegistration = null;
                pending.run();
            }
        }
        if (holder == null) {
            Registry<R> registry = registry();
            if (registry != null) {
                registry.get(deferredKey).ifPresent(ref -> holder = ref);
            }
        }
        if (holder == null && required) {
            throw new IllegalStateException("Registry entry not present: " + deferredKey);
        }
        return holder;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T value() {
        return (T) Objects.requireNonNull(delegate(true)).value();
    }

    @Override
    public T get() {
        return value();
    }

    public Optional<T> asOptional() {
        return isBound() ? Optional.of(get()) : Optional.empty();
    }

    public Identifier getId() {
        return deferredKey.identifier();
    }

    public ResourceKey<R> getKey() {
        return deferredKey;
    }

    @Override
    public ResourceKey<R> key() {
        return deferredKey;
    }

    @Override
    public ResourceKey<R> keyOrNull() {
        return deferredKey;
    }

    public Holder<R> getDelegate() {
        return Objects.requireNonNull(delegate(true));
    }

    /**
     * Returns the registry's own holder for a bound {@link DeferredHolder}, otherwise {@code holder} unchanged. Vanilla
     * keys effect and attribute maps by holder, and the registry's {@link Holder.Reference} uses identity
     * equals/hashCode, so a DeferredHolder must be swapped for it before it reaches those maps.
     */
    @SuppressWarnings("unchecked")
    public static <T> Holder<T> unwrap(Holder<T> holder) {
        if (holder instanceof DeferredHolder<?, ?> deferred) {
            Holder<?> bound = deferred.delegate(false);
            if (bound != null) {
                return (Holder<T>) bound;
            }
        }
        return holder;
    }

    @Override
    public boolean isBound() {
        Holder<R> h = delegate(false);
        return h != null && h.isBound();
    }

    @Override
    public boolean areComponentsBound() {
        Holder<R> h = delegate(false);
        return h != null && h.areComponentsBound();
    }

    @Override
    public boolean is(Identifier id) {
        return id.equals(deferredKey.identifier());
    }

    @Override
    public boolean is(ResourceKey<R> key) {
        return key == deferredKey || key.equals(deferredKey);
    }

    @Override
    public boolean is(Predicate<ResourceKey<R>> filter) {
        return filter.test(deferredKey);
    }

    @Override
    public boolean is(TagKey<R> tag) {
        return getDelegate().is(tag);
    }

    @Override
    public boolean is(Holder<R> other) {
        return other.is(deferredKey);
    }

    @Override
    public Stream<TagKey<R>> tags() {
        return getDelegate().tags();
    }

    @Override
    public DataComponentMap components() {
        return getDelegate().components();
    }

    @Override
    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(deferredKey);
    }

    @Override
    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(deferredKey);
    }

    @Override
    public Kind kind() {
        return Kind.REFERENCE;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<R> owner) {
        return getDelegate().canSerializeIn(owner);
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof Holder.Reference<?> h && deferredKey.equals(h.keyOrNull());
    }

    @Override
    public int hashCode() {
        return deferredKey.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder{" + deferredKey + "}";
    }
}
