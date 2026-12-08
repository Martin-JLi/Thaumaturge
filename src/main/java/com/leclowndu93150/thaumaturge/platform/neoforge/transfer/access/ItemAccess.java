package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.access;

import com.leclowndu93150.thaumaturge.platform.neoforge.capabilities.ItemCapability;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.TransferPreconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.ContextItemAccess;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.VanillaContainerWrapper;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.PlayerInventoryStorage;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Access to the location of an item, used as context by item capabilities (NeoForge's {@code ItemAccess}). Player
 * accesses are implemented on top of Fabric's {@link ContainerItemContext}, which has the same semantics (overflow goes
 * to the inventory or is dropped, creative interactions are infinite).
 */
public interface ItemAccess {
    static ItemAccess forPlayerInteraction(Player player, InteractionHand hand) {
        return new ContextItemAccess(ContainerItemContext.forPlayerInteraction(player, hand));
    }

    static ItemAccess forInfiniteMaterials(Player player, ItemStack contents) {
        if (!player.hasInfiniteMaterials()) {
            throw new IllegalArgumentException("Player " + player + " does not have infinite materials");
        }
        return new ContextItemAccess(ContainerItemContext.forCreativeInteraction(player, contents));
    }

    static ItemAccess forPlayerCursor(Player player, AbstractContainerMenu menu) {
        return new ContextItemAccess(ContainerItemContext.ofPlayerCursor(player, menu));
    }

    static ItemAccess forPlayerSlot(Player player, int slot) {
        return new ContextItemAccess(ContainerItemContext.ofPlayerSlot(player, PlayerInventoryStorage.of(player).getSlot(slot)));
    }

    static ItemAccess forHandlerIndex(ResourceHandler<ItemResource> handler, int index) {
        return new HandlerItemAccess(handler, index);
    }

    static ItemAccess forHandlerIndexStrict(ResourceHandler<ItemResource> handler, int index) {
        return new HandlerItemAccess(com.leclowndu93150.thaumaturge.platform.neoforge.transfer.RangedResourceHandler.ofSingleIndex(handler, index), 0);
    }

    static ItemAccess forStack(ItemStack stack) {
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Expected stack to be non-empty.");
        }
        return new StackItemAccess(stack);
    }

    /** {@return an access to a Fabric container item context} */
    static ItemAccess forFabricContext(ContainerItemContext context) {
        return new ContextItemAccess(context);
    }

    default ItemAccess oneByOne() {
        return new OneByOneItemAccess(this);
    }

    default <T> @Nullable T getCapability(ItemCapability<T, ItemAccess> capability) {
        return capability.getCapability(getResource().toStack(), this);
    }

    ItemResource getResource();

    int getAmount();

    int insert(ItemResource resource, int amount, TransactionContext transaction);

    int extract(ItemResource resource, int amount, TransactionContext transaction);

    default int exchange(ItemResource newResource, int amount, @Nullable TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(newResource, amount);
        ItemResource current = getResource();
        TransferPreconditions.checkNonEmpty(current);
        try (Transaction sub = Transaction.open(transaction)) {
            int extracted = extract(current, amount, sub);
            if (extracted > 0 && insert(newResource, extracted, sub) == extracted) {
                sub.commit();
                return extracted;
            }
        }
        return 0;
    }
}

final class StackItemAccess implements ItemAccess {
    private final net.minecraft.world.item.Item item;
    private final ResourceHandler<ItemResource> wrapper;

    StackItemAccess(ItemStack stack) {
        this.item = stack.getItem();
        this.wrapper = VanillaContainerWrapper.ofUncached(new SimpleContainer(stack) {
            // Avoid clamping oversized stacks to their max stack size.
            @Override
            public void setItem(int slot, ItemStack newStack) {
                getItems().set(slot, newStack);
                setChanged();
            }
        });
    }

    @Override
    public ItemResource getResource() {
        return wrapper.getResource(0);
    }

    @Override
    public int getAmount() {
        return wrapper.getAmountAsInt(0);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        if (!resource.is(item)) {
            // Never change the item of the underlying stack.
            return 0;
        }
        return wrapper.insert(resource, amount, transaction);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        return wrapper.extract(resource, amount, transaction);
    }
}

record OneByOneItemAccess(ItemAccess delegate) implements ItemAccess {
    @Override
    public ItemResource getResource() {
        return delegate.getResource();
    }

    @Override
    public int getAmount() {
        return Math.min(1, delegate.getAmount());
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        return delegate.insert(resource, Math.min(amount, 1), transaction);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        return delegate.extract(resource, Math.min(amount, 1), transaction);
    }
}
