package com.leclowndu93150.thaumaturge.client.accessory;

import com.leclowndu93150.thaumaturge.client.input.TTKeybinds;
import com.leclowndu93150.thaumaturge.content.accessory.Accessories;
import com.leclowndu93150.thaumaturge.content.accessory.OpenAccessoriesPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/** Client half of the built-in accessory slots: screen registration, keybind and inventory button. */
public final class AccessoryClient {
    public static final KeyMapping OPEN_ACCESSORIES = new KeyMapping("key.thaumaturge.open_accessories", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, TTKeybinds.CATEGORY);
    private static final int BUTTON_SIZE = 12;

    private AccessoryClient() {}

    public static void init() {
        MenuScreens.register(Accessories.MENU, AccessoryScreen::new);
        KeyMappingHelper.registerKeyMapping(OPEN_ACCESSORIES);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_ACCESSORIES.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    ClientPlayNetworking.send(OpenAccessoriesPayload.INSTANCE);
                }
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof InventoryScreen) {
                int left = (width - 176) / 2;
                int top = (height - 166) / 2;
                Button button = Button.builder(Component.literal("A"), b -> ClientPlayNetworking.send(OpenAccessoriesPayload.INSTANCE))
                        .bounds(left + 176 - BUTTON_SIZE - 4, top + 4, BUTTON_SIZE, BUTTON_SIZE).tooltip(Tooltip.create(Component.translatable("container.thaumaturge.accessories"))).build();
                Screens.getWidgets(screen).add(button);
            }
        });
    }
}
