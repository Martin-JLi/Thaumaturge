package com.leclowndu93150.thaumaturge.content.accessory;

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Accessory slots in one row above the standard player inventory (chest-style layout). */
public final class AccessoryMenu extends AbstractContainerMenu {
    public static final int SLOT_X = 8;
    public static final int SLOT_Y = 18;
    public static final int INVENTORY_Y = SLOT_Y + 18 + 13;

    private final Container accessories;

    /** Client constructor; the real contents arrive through normal menu slot sync. */
    public AccessoryMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new AccessoryInventory());
    }

    public AccessoryMenu(int containerId, Inventory inventory, Container accessories) {
        super(Accessories.MENU, containerId);
        this.accessories = accessories;
        AccessorySlot[] types = AccessorySlot.values();
        for (int i = 0; i < types.length; i++) {
            addSlot(new AccessorySlotView(accessories, i, types[i], SLOT_X + i * 18, SLOT_Y));
        }
        addStandardInventorySlots(inventory, 8, INVENTORY_Y);
    }

    @Override
    public boolean stillValid(Player player) {
        return accessories.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int accessoryCount = accessories.getContainerSize();
        if (slotIndex < accessoryCount) {
            if (!moveItemStackTo(stack, accessoryCount, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, accessoryCount, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    public static final class AccessorySlotView extends Slot {
        private final AccessorySlot type;

        AccessorySlotView(Container container, int index, AccessorySlot type, int x, int y) {
            super(container, index, x, y);
            this.type = type;
        }

        public AccessorySlot type() {
            return type;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return type.accepts(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public @Nullable Identifier getNoItemIcon() {
            return type.emptyIcon();
        }
    }
}
