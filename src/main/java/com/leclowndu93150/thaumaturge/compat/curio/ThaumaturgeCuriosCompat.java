package com.leclowndu93150.thaumaturge.compat.curio;

import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import com.leclowndu93150.thaumaturge.api.items.IHoverGear;
import com.leclowndu93150.thaumaturge.api.items.IVisDiscountGear;
import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import com.leclowndu93150.thaumaturge.content.accessory.Accessories;
import com.leclowndu93150.thaumaturge.content.accessory.AccessoryInventory;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.AmuletVisItem;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.VerdantCharmItem;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.VoidseerCharmItem;
import com.leclowndu93150.thaumaturge.content.equipment.hover.HoverManager;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;
import com.leclowndu93150.thaumaturge.registry.TTAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Accessory-slot integration. On NeoForge this talked to Curios; on Fabric it is backed by the built-in accessory
 * inventory ({@link Accessories}). The public static API is unchanged so callers did not need to change.
 */
public final class ThaumaturgeCuriosCompat {
    /** Accessory slots are always available on Fabric (replaces {@code ModList.isLoaded(CURIOS)} checks). */
    public static final boolean ENABLED = true;

    private ThaumaturgeCuriosCompat() {}

    public static void init(IEventBus modBus) {
        Accessories.init();
        GogglesAccess.bindCurios(ThaumaturgeCuriosCompat::anyCurioMatches);
    }

    /** Per-tick behaviour of a worn accessory (was {@code ICurio#curioTick}). */
    public static void tickWorn(ItemStack stack, LivingEntity wearer) {
        if (stack.getItem() instanceof AmuletVisItem amulet) {
            amulet.wornTick(stack, wearer);
        } else if (stack.getItem() instanceof VerdantCharmItem charm) {
            charm.wornTick(stack, wearer);
        } else if (stack.getItem() instanceof VoidseerCharmItem charm) {
            charm.wornTick(stack, wearer);
        } else if (stack.getItem() instanceof IHoverGear gear && wearer instanceof ServerPlayer player && !(player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof IHoverGear)) {
            HoverManager.tick(player, stack, gear);
        }
    }

    /** Called when an accessory is removed from or replaced in its slot (was {@code ICurio#onUnequip}). */
    public static void onUnequip(ItemStack removed, ItemStack replacement, LivingEntity wearer) {
        if (removed.getItem() instanceof VoidseerCharmItem && !replacement.is(removed.getItem())) {
            VoidseerCharmItem.clearDiscount(wearer);
        }
    }

    /** Attribute bonuses granted by a worn accessory (was the CurioAttributeModifierEvent listener). */
    public static void applySlotModifiers(LivingEntity wearer, Identifier modifierId, ItemStack stack) {
        AttributeInstance visDiscount = wearer.getAttribute(TTAttributes.VIS_DISCOUNT);
        if (visDiscount == null) {
            return;
        }
        float contribution = stack.getItem() instanceof IVisDiscountGear gear ? (float) gear.getVisDiscount(stack) / 100 : 0;
        if (contribution != 0) {
            visDiscount.addOrUpdateTransientModifier(new AttributeModifier(modifierId, contribution, AttributeModifier.Operation.ADD_VALUE));
        } else {
            visDiscount.removeModifier(modifierId);
        }
    }

    public static List<ItemStack> equippedCurios(LivingEntity entity) {
        AccessoryInventory inventory = Accessories.get(entity);
        List<ItemStack> stacks = new ArrayList<>(inventory.getContainerSize());
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        return stacks;
    }

    public static ItemStack findCurio(LivingEntity entity, Predicate<ItemStack> predicate) {
        AccessoryInventory inventory = Accessories.get(entity);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && predicate.test(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean anyCurioMatches(LivingEntity entity, Predicate<ItemStack> predicate) {
        return !findCurio(entity, predicate).isEmpty();
    }

    public static boolean isCurioEquipped(LivingEntity entity, Item item) {
        return anyCurioMatches(entity, stack -> stack.is(item));
    }

    public static ItemStack extractCurio(LivingEntity entity, Item item) {
        AccessoryInventory inventory = Accessories.get(entity);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(item)) {
                ItemStack removed = inventory.getItem(slot).copy();
                inventory.setItem(slot, ItemStack.EMPTY);
                return removed;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean rechargeFirstCurio(Player player) {
        AccessoryInventory inventory = Accessories.get(player);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (RechargeAccess.rechargeItem(player.level(), inventory.getItem(slot), player.blockPosition(), player, 1) > 0.0F) {
                return true;
            }
        }
        return false;
    }

    public static List<CurioPouchRef> equippedPouches(LivingEntity entity, Predicate<ItemStack> predicate) {
        AccessoryInventory inventory = Accessories.get(entity);
        List<CurioPouchRef> refs = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && predicate.test(stack)) {
                refs.add(new CurioPouchRef(inventory, slot));
            }
        }
        return refs;
    }

    public record CurioPouchRef(Container handler, int slot) {
        public ItemStack stack() {
            return handler.getItem(slot);
        }

        public void setStack(ItemStack stack) {
            handler.setItem(slot, stack);
        }
    }
}
