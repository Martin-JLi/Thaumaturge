package com.leclowndu93150.thaumaturge.content.accessory;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.compat.curio.ThaumaturgeCuriosCompat;
import com.leclowndu93150.thaumaturge.content.entity.EntityActions;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.attachment.AttachmentType;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.DeferredRegister;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.NeoForgeRegistries;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Built-in replacement for Curios on Fabric: a fixed set of accessory slots per player (see {@link AccessorySlot}).
 * Equipped items tick, grant their attribute bonuses, are dropped on death unless keepInventory is on, and are synced
 * to every client tracking the player so worn accessories can be rendered.
 */
public final class Accessories {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, TTIds.MODID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AccessoryInventory>> INVENTORY = ATTACHMENTS.register("accessories",
            () -> AttachmentType.builder(AccessoryInventory::new).serialize(AccessoryInventory.CODEC).sync(AccessoryInventory.STREAM_CODEC).build());
    public static final MenuType<AccessoryMenu> MENU = new MenuType<>(AccessoryMenu::new, FeatureFlags.VANILLA_SET);
    private static final int CONTENT_CHECK_INTERVAL = 10;

    private Accessories() {}

    public static void init() {
        ATTACHMENTS.register(ModLoader.MOD_BUS);
        Registry.register(BuiltInRegistries.MENU, TTIds.rl("accessories"), MENU);

        PayloadTypeRegistry.serverboundPlay().register(OpenAccessoriesPayload.TYPE, OpenAccessoriesPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(OpenAccessoriesPayload.TYPE, (payload, context) -> open(context.player()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            boolean checkContents = server.getTickCount() % CONTENT_CHECK_INTERVAL == 0;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tick(player, checkContents);
            }
        });
        ServerPlayerEvents.JOIN.register(player -> applyModifiers(player, get(player)));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> applyModifiers(newPlayer, get(newPlayer)));
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (alive || newPlayer.level().getGameRules().get(GameRules.KEEP_INVENTORY) || oldPlayer.isSpectator()) {
                AccessoryInventory from = get(oldPlayer);
                AccessoryInventory to = get(newPlayer);
                for (int slot = 0; slot < AccessorySlot.COUNT; slot++) {
                    to.setItem(slot, from.getItem(slot).copy());
                }
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player && !player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
                dropAll(player);
            }
        });
    }

    /** The accessory inventory of an entity (created empty on first access). */
    public static AccessoryInventory get(LivingEntity entity) {
        AccessoryInventory inventory = entity.getData(INVENTORY);
        inventory.setOwner(entity);
        return inventory;
    }

    public static void open(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new AccessoryMenu(id, inventory, get(p)), Component.translatable("container.thaumaturge.accessories")));
    }

    private static void tick(ServerPlayer player, boolean checkContents) {
        AccessoryInventory inventory = get(player);
        if (checkContents) {
            detectChanges(player, inventory, true);
        }
        for (int slot = 0; slot < AccessorySlot.COUNT; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                ThaumaturgeCuriosCompat.tickWorn(stack, player);
            }
        }
    }

    static void onContentsChanged(LivingEntity owner, AccessoryInventory inventory) {
        if (owner.level().isClientSide()) {
            return;
        }
        detectChanges(owner, inventory, false);
        owner.syncData(INVENTORY);
    }

    /** Fires unequip callbacks and refreshes attribute bonuses for every slot whose item changed. */
    private static void detectChanges(LivingEntity owner, AccessoryInventory inventory, boolean syncIfChanged) {
        boolean anyChanged = false;
        for (int slot = 0; slot < AccessorySlot.COUNT; slot++) {
            ItemStack previous = inventory.lastSeen(slot);
            ItemStack current = inventory.getItem(slot);
            if (ItemStack.matches(previous, current)) {
                continue;
            }
            anyChanged = true;
            if (!previous.isEmpty() && !ItemStack.isSameItem(previous, current)) {
                ThaumaturgeCuriosCompat.onUnequip(previous, current, owner);
            }
            inventory.markSeen(slot, current);
        }
        if (anyChanged) {
            applyModifiers(owner, inventory);
            if (syncIfChanged) {
                owner.syncData(INVENTORY);
            }
        }
    }

    private static void applyModifiers(LivingEntity owner, AccessoryInventory inventory) {
        AccessorySlot[] slots = AccessorySlot.values();
        for (int slot = 0; slot < slots.length; slot++) {
            ThaumaturgeCuriosCompat.applySlotModifiers(owner, slots[slot].modifierId(), inventory.getItem(slot));
        }
    }

    private static void dropAll(ServerPlayer player) {
        AccessoryInventory inventory = get(player);
        for (int slot = 0; slot < AccessorySlot.COUNT; slot++) {
            ItemStack stack = inventory.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                EntityActions.drop(player, stack, true, false);
            }
        }
        inventory.setChanged();
    }
}
