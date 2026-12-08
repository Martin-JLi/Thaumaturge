package com.leclowndu93150.thaumaturge.platform.neoforge.common.data;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Mirror of NeoForge 26.3's {@code BlockTagCopyingItemTagProvider}. */
public abstract class BlockTagCopyingItemTagProvider extends ItemTagsProvider {
    private final CompletableFuture<TagsProvider.TagLookup<Block>> blockTags;
    private final Map<TagKey<Block>, TagKey<Item>> tagsToCopy = new LinkedHashMap<>();

    public BlockTagCopyingItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, String modId) {
        super(output, lookupProvider, modId);
        this.blockTags = blockTags;
    }

    protected void copy(BlockItemTagId tag) {
        copy(tag.block(), tag.item());
    }

    protected void copy(TagKey<Block> blockTag, TagKey<Item> itemTag) {
        this.tagsToCopy.put(blockTag, itemTag);
    }

    @Override
    protected CompletableFuture<HolderLookup.Provider> createContentsProvider() {
        return super.createContentsProvider().thenCombine(this.blockTags, (provider, blockTags) -> {
            this.tagsToCopy.forEach((fromBlockTag, toItemTag) -> {
                TagBuilder toBuilder = this.getOrCreateRawBuilder(toItemTag);
                TagBuilder fromBuilder = blockTags.apply(fromBlockTag).orElseThrow(() -> new IllegalStateException("Missing block tag " + fromBlockTag.location()));
                fromBuilder.build().forEach(toBuilder::add);
                fromBuilder.getRemovals().forEach(toBuilder::remove);
            });
            return provider;
        });
    }
}
