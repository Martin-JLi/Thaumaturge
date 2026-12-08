package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Vanilla {@code TypedInstance#is(Holder)} compares holders by identity, but our {@link DeferredHolder} is a stand-alone
 * holder distinct from the registry's reference, so {@code state.is(TTBlocks.X)} was always false on Fabric (NeoForge
 * handles this natively). Match deferred holders by registry id instead.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateDeferredIsMixin implements TypedInstance<Block> {
    @Override
    public boolean is(Holder<Block> type) {
        Holder<Block> actual = this.typeHolder();
        return actual == type || type instanceof DeferredHolder<?, ?> deferred && actual.is(deferred.getId());
    }
}
