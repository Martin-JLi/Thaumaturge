package com.leclowndu93150.thaumaturge.platform.neoforge.common.data;

import com.leclowndu93150.thaumaturge.platform.datagen.IntrinsicTagAppender;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Mirror of NeoForge 26.3's {@code BlockTagsProvider}; its appenders additionally accept {@link Block} instances. */
public abstract class BlockTagsProvider extends TagsProvider<Block> {
    public BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId) {
        super(output, Registries.BLOCK, lookupProvider);
    }

    @Override
    protected IntrinsicTagAppender<Block> tag(TagKey<Block> tag) {
        return new IntrinsicTagAppender<>(getOrCreateRawBuilder(tag), block -> block.builtInRegistryHolder().key());
    }

    @Override
    protected IntrinsicTagAppender<Block> tag(TagKey<Block> tag, boolean replace) {
        return tag(tag).replace(replace);
    }
}
