package com.leclowndu93150.thaumaturge.platform.neoforge.common.data;

import com.leclowndu93150.thaumaturge.platform.datagen.IntrinsicTagAppender;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Mirror of NeoForge 26.3's {@code ItemTagsProvider}; its appenders additionally accept {@link Item} instances. */
public abstract class ItemTagsProvider extends TagsProvider<Item> {
    public ItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
        super(output, Registries.ITEM, lookupProvider);
    }

    @Override
    protected IntrinsicTagAppender<Item> tag(TagKey<Item> tag) {
        return new IntrinsicTagAppender<>(getOrCreateRawBuilder(tag), item -> item.builtInRegistryHolder().key());
    }

    @Override
    protected IntrinsicTagAppender<Item> tag(TagKey<Item> tag, boolean replace) {
        return tag(tag).replace(replace);
    }
}
