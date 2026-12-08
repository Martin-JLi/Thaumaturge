package com.leclowndu93150.thaumaturge.client.input;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientTickEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class TTKeybinds {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(TTIds.rl("main"));
    public static final KeyMapping OPEN_THAUMONOMICON = new KeyMapping("key.thaumaturge.thaumonomicon", InputConstants.Type.KEYBOARD, InputConstants.KEY_N, CATEGORY);
    public static final KeyMapping CHANGE_FOCUS = new KeyMapping("key.thaumaturge.change_focus", InputConstants.KEY_F, CATEGORY);
    public static final KeyMapping MISC_TOGGLE = new KeyMapping("key.thaumaturge.misc_toggle", InputConstants.KEY_G, CATEGORY);
    public static final KeyMapping TOGGLE_HOVER = new KeyMapping("key.thaumaturge.toggle_hover", InputConstants.KEY_H, CATEGORY);

    private TTKeybinds() {}

    @SubscribeEvent
    public static void onRegisterMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(OPEN_THAUMONOMICON);
        event.register(CHANGE_FOCUS);
        event.register(MISC_TOGGLE);
        event.register(TOGGLE_HOVER);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().gui.screen() != null)
            return;
        while (OPEN_THAUMONOMICON.consumeClick()) {
            Minecraft.getInstance().gui.setScreen(ThaumonomiconBrowserScreen.reopen());
        }
    }
}
