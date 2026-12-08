package com.leclowndu93150.thaumaturge.platform.datagen;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;

/**
 * {@link TagAppender} returned by the platform block/item tag providers. On top of the 26.3 key-only API it accepts
 * registry objects directly (like the pre-26.2 intrinsic appenders) and keeps NeoForge's {@code addTags},
 * {@code addOptionalTags}, {@code add(TagEntry)} and {@code replace} conveniences.
 */
public final class IntrinsicTagAppender<T> implements TagAppender<T> {
    private final TagBuilder builder;
    private final Function<T, ResourceKey<T>> keyExtractor;

    public IntrinsicTagAppender(TagBuilder builder, Function<T, ResourceKey<T>> keyExtractor) {
        this.builder = builder;
        this.keyExtractor = keyExtractor;
    }

    public IntrinsicTagAppender<T> add(T element) {
        return add(this.keyExtractor.apply(element));
    }

    @SafeVarargs
    public final IntrinsicTagAppender<T> add(T... elements) {
        for (T element : elements) {
            add(element);
        }
        return this;
    }

    public IntrinsicTagAppender<T> addOptional(T element) {
        return addOptional(this.keyExtractor.apply(element));
    }

    public IntrinsicTagAppender<T> remove(T element) {
        return remove(this.keyExtractor.apply(element));
    }

    public IntrinsicTagAppender<T> add(TagEntry entry) {
        this.builder.add(entry);
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> add(ResourceKey<T> element) {
        this.builder.addElement(element.identifier());
        return this;
    }

    @SafeVarargs
    @Override
    public final IntrinsicTagAppender<T> add(ResourceKey<T>... elements) {
        return addAll(Arrays.stream(elements));
    }

    @Override
    public IntrinsicTagAppender<T> addAll(Collection<ResourceKey<T>> elements) {
        elements.forEach(this::add);
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> addAll(Stream<ResourceKey<T>> elements) {
        elements.forEach(this::add);
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> addOptional(ResourceKey<T> element) {
        this.builder.addOptionalElement(element.identifier());
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> addTag(TagKey<T> tag) {
        if (!"thaumaturge".equals(tag.location().getNamespace()) && this.builder instanceof net.fabricmc.fabric.impl.datagen.TagBuilderHooks hooks) {
            // Tags from vanilla/other namespaces aren't visible to Fabric datagen's reference check; still required at runtime.
            hooks.fabric_forceAddTag(tag.location());
        } else {
            this.builder.addTag(tag.location());
        }
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> addOptionalTag(TagKey<T> tag) {
        this.builder.addOptionalTag(tag.location());
        return this;
    }

    @SafeVarargs
    public final IntrinsicTagAppender<T> addTags(TagKey<T>... tags) {
        for (TagKey<T> tag : tags) {
            addTag(tag);
        }
        return this;
    }

    @SafeVarargs
    public final IntrinsicTagAppender<T> addOptionalTags(TagKey<T>... tags) {
        for (TagKey<T> tag : tags) {
            addOptionalTag(tag);
        }
        return this;
    }

    public IntrinsicTagAppender<T> replace() {
        return replace(true);
    }

    public IntrinsicTagAppender<T> replace(boolean replace) {
        this.builder.setReplace(replace);
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> setReplace(boolean replace) {
        return replace(replace);
    }

    @Override
    public IntrinsicTagAppender<T> remove(ResourceKey<T> element) {
        this.builder.removeElement(element.identifier());
        return this;
    }

    @SafeVarargs
    @Override
    public final IntrinsicTagAppender<T> remove(ResourceKey<T>... elements) {
        return removeAll(Arrays.stream(elements));
    }

    @Override
    public IntrinsicTagAppender<T> removeAll(Collection<ResourceKey<T>> elements) {
        elements.forEach(this::remove);
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> removeAll(Stream<ResourceKey<T>> elements) {
        elements.forEach(this::remove);
        return this;
    }

    @Override
    public IntrinsicTagAppender<T> removeTag(TagKey<T> tag) {
        this.builder.removeTag(tag.location());
        return this;
    }

    @Override
    public TagBuilder getBuilder() {
        return this.builder;
    }
}
