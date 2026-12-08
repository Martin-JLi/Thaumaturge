package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Injected into {@link ItemStack}: NeoForge's capability methods of {@code IItemStackExtension}. */
public interface IItemStackCapabilityExtension {
    default <T, C extends @Nullable Object> @Nullable T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability((ItemStack) this, context);
    }

    default <T> @Nullable T getCapability(ItemCapability<T, @Nullable Void> capability) {
        return capability.getCapability((ItemStack) this, null);
    }
}
