package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.IndexModifier;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.Transaction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Menu slot backed by an index of a {@link ResourceHandler}. Includes the behaviour of NeoForge's {@code StackCopySlot}:
 * the handler only exposes copies, so changes made to the returned stack are written back in {@link #setChanged()}.
 */
public class ResourceHandlerSlot extends Slot {
    private static final SimpleContainer EMPTY_CONTAINER = new SimpleContainer(0);

    private final ResourceHandler<ItemResource> handler;
    private final IndexModifier<ItemResource> slotModifier;
    private @Nullable ItemStack cachedReturnedStack = null;

    public ResourceHandlerSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier, int handlerSlot, int xPosition, int yPosition) {
        super(EMPTY_CONTAINER, handlerSlot, xPosition, yPosition);
        this.handler = handler;
        this.slotModifier = slotModifier;
    }

    protected ItemStack getStackCopy() {
        return handler.getResource(getContainerSlot()).toStack(handler.getAmountAsInt(getContainerSlot()));
    }

    protected void setStackCopy(ItemStack stack) {
        slotModifier.set(getContainerSlot(), ItemResource.of(stack), stack.getCount());
    }

    /** NeoForge name for {@link #getContainerSlot()}. */
    public int getSlotIndex() {
        return getContainerSlot();
    }

    @Override
    public final ItemStack getItem() {
        return cachedReturnedStack = getStackCopy();
    }

    @Override
    public final void set(ItemStack stack) {
        setStackCopy(stack);
        cachedReturnedStack = stack;
    }

    @Override
    public final void setChanged() {
        if (cachedReturnedStack != null && !ItemStack.matches(cachedReturnedStack, getStackCopy())) {
            set(cachedReturnedStack);
        }
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack stack = getStackCopy().copy();
        ItemStack removed = stack.split(amount);
        set(stack);
        cachedReturnedStack = null;
        return removed;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        return handler.isValid(getContainerSlot(), ItemResource.of(stack));
    }

    @Override
    public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {}

    @Override
    public int getMaxStackSize() {
        return handler.getCapacityAsInt(getContainerSlot(), ItemResource.EMPTY);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return handler.getCapacityAsInt(getContainerSlot(), ItemResource.of(stack));
    }

    @Override
    public boolean mayPickup(Player player) {
        ItemResource resource = handler.getResource(getContainerSlot());
        if (resource.isEmpty()) {
            return false;
        }
        try (Transaction tx = Transaction.openRoot()) {
            return handler.extract(getContainerSlot(), resource, 1, tx) == 1;
        }
    }

    public ResourceHandler<ItemResource> getResourceHandler() {
        return handler;
    }

    public boolean isSameInventory(Slot other) {
        return other instanceof ResourceHandlerSlot slot && slot.handler == handler;
    }
}
