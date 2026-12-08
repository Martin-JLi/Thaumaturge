package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/** NeoForge 26.1 axe stripping data map value. */
public record Strippable(Block strippedBlock) {
    public static final Codec<Strippable> STRIPPED_BLOCK_CODEC = BuiltInRegistries.BLOCK.byNameCodec().xmap(Strippable::new, Strippable::strippedBlock);
    public static final Codec<Strippable> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(in -> in.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("stripped_block").forGetter(Strippable::strippedBlock)).apply(in, Strippable::new)),
            STRIPPED_BLOCK_CODEC);
}
