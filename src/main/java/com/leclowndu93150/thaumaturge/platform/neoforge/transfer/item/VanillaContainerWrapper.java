package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.ResourceKind;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.StorageResourceHandler;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.PlayerInventoryStorage;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;

/**
 * Wraps a vanilla {@link Container} as an item handler. Backed by Fabric's {@link ContainerStorage}, which implements
 * the same semantics as NeoForge's wrapper (transactional slot snapshots, {@code setChanged} on final commit, furnace
 * and brewing stand special cases, double chest change propagation, reuse of the original stack instance) and is the
 * same object other Fabric mods see for this container.
 */
public final class VanillaContainerWrapper {
    private VanillaContainerWrapper() {}

    public static ResourceHandler<ItemResource> of(Container container) {
        if (container instanceof Inventory inventory) {
            return StorageResourceHandler.of(PlayerInventoryStorage.of(inventory), ResourceKind.ITEM);
        }
        return StorageResourceHandler.of(ContainerStorage.of(container, null), ResourceKind.ITEM);
    }

    public static ResourceHandler<ItemResource> ofUncached(Container container) {
        // Fabric caches wrappers weakly by container; a fresh container yields a fresh wrapper.
        return of(container);
    }
}
