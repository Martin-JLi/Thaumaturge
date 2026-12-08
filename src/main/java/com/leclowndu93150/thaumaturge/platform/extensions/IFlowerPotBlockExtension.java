package com.leclowndu93150.thaumaturge.platform.extensions;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/**
 * NeoForge 26.1 patch method on {@link net.minecraft.world.level.block.FlowerPotBlock}, implemented by
 * {@code FlowerPotBlockMixin}: registers a full pot for a plant on the empty pot.
 */
public interface IFlowerPotBlockExtension {
    default void addPlant(Identifier flower, Supplier<? extends Block> fullPot) {
        throw new IllegalStateException("Implemented by FlowerPotBlockMixin");
    }
}
