package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Item counterpart of {@link BlockStateDeferredIsMixin}: makes {@code stack.is(TTItems.X)} match our stand-alone
 * {@link DeferredHolder} by registry id instead of holder identity.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackDeferredIsMixin implements ItemInstance {
    @Override
    public boolean is(Holder<Item> type) {
        Holder<Item> actual = this.typeHolder();
        return actual == type || type instanceof DeferredHolder<?, ?> deferred && actual.is(deferred.getId());
    }
}
