package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IFlowerPotBlockExtension;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FlowerPotBlock.class)
public abstract class FlowerPotBlockMixin implements IFlowerPotBlockExtension {
    @Shadow
    @Final
    private static Map<Block, Block> POTTED_BY_CONTENT;

    /** Vanilla keeps a single plant-to-pot map keyed by the empty pot implicitly; only the empty pot accepts plants. */
    @Override
    public void addPlant(Identifier flower, Supplier<? extends Block> fullPot) {
        if ((Object) this != Blocks.FLOWER_POT) {
            throw new IllegalArgumentException("Cannot add plant to non-empty pot: " + this);
        }
        POTTED_BY_CONTENT.put(BuiltInRegistries.BLOCK.getValue(flower), fullPot.get());
    }
}
