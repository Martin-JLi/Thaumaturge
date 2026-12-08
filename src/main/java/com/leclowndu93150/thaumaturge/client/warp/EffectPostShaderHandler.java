package com.leclowndu93150.thaumaturge.client.warp;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class EffectPostShaderHandler {
    private static final Identifier DEATH_GAZE_SHADER = TTIds.rl("death_gaze");
    private static final Identifier BLURRED_VISION_SHADER = TTIds.rl("blurred_vision");
    private static final Identifier UNNATURAL_HUNGER_SHADER = TTIds.rl("unnatural_hunger");
    private static final Identifier SUN_SCORNED_SHADER = TTIds.rl("sun_scorned");

    private static @Nullable Identifier active;

    private EffectPostShaderHandler() {}

    /** The effect shader to request this frame, or null; read by {@code GameRendererMixin}. */
    public static @Nullable Identifier activeShader() {
        return active;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        active = player == null || mc.getCameraEntity() != player ? null : desiredShader(player);
    }

    private static @Nullable Identifier desiredShader(LocalPlayer player) {
        if (player.hasEffect(TTMobEffects.DEATH_GAZE)) {
            return DEATH_GAZE_SHADER;
        }
        if (player.hasEffect(TTMobEffects.BLURRED_VISION)) {
            return BLURRED_VISION_SHADER;
        }
        if (player.hasEffect(TTMobEffects.UNNATURAL_HUNGER)) {
            return UNNATURAL_HUNGER_SHADER;
        }
        if (player.hasEffect(TTMobEffects.SUN_SCORNED)) {
            return SUN_SCORNED_SHADER;
        }
        return null;
    }
}
