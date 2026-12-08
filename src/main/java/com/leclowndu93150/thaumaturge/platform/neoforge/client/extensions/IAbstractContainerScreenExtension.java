package com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions;

import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** Injected into {@code AbstractContainerScreen}: NeoForge's public accessors. Implemented by {@code AbstractContainerScreenAccessorMixin}. */
public interface IAbstractContainerScreenExtension {
    default int getGuiLeft() {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    default int getGuiTop() {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    default @Nullable Slot getSlotUnderMouse() {
        throw new UnsupportedOperationException("Implemented via mixin");
    }
}
