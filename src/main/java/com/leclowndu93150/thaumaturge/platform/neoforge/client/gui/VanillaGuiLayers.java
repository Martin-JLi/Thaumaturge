package com.leclowndu93150.thaumaturge.platform.neoforge.client.gui;

import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

/** Identifiers for the vanilla {@link GuiLayer GUI layers}, in the order NeoForge renders them. */
public final class VanillaGuiLayers {
    public static final Identifier CAMERA_OVERLAYS = Identifier.withDefaultNamespace("camera_overlays");
    public static final Identifier CROSSHAIR = Identifier.withDefaultNamespace("crosshair");
    public static final Identifier AFTER_CAMERA_DECORATIONS = Identifier.withDefaultNamespace("after_camera_decorations");
    public static final Identifier HOTBAR = Identifier.withDefaultNamespace("hotbar");
    public static final Identifier PLAYER_HEALTH = Identifier.withDefaultNamespace("player_health");
    public static final Identifier ARMOR_LEVEL = Identifier.withDefaultNamespace("armor_level");
    public static final Identifier FOOD_LEVEL = Identifier.withDefaultNamespace("food_level");
    public static final Identifier VEHICLE_HEALTH = Identifier.withDefaultNamespace("vehicle_health");
    public static final Identifier AIR_LEVEL = Identifier.withDefaultNamespace("air_level");
    public static final Identifier CONTEXTUAL_INFO_BAR_BACKGROUND = Identifier.withDefaultNamespace("contextual_info_bar_background");
    public static final Identifier EXPERIENCE_LEVEL = Identifier.withDefaultNamespace("experience_level");
    public static final Identifier CONTEXTUAL_INFO_BAR = Identifier.withDefaultNamespace("contextual_info_bar");
    public static final Identifier SELECTED_ITEM_NAME = Identifier.withDefaultNamespace("selected_item_name");
    public static final Identifier SPECTATOR_TOOLTIP = Identifier.withDefaultNamespace("spectator_tooltip");
    public static final Identifier EFFECTS = Identifier.withDefaultNamespace("effects");
    public static final Identifier BOSS_OVERLAY = Identifier.withDefaultNamespace("boss_overlay");
    public static final Identifier SLEEP_OVERLAY = Identifier.withDefaultNamespace("sleep_overlay");
    public static final Identifier DEMO_OVERLAY = Identifier.withDefaultNamespace("demo_overlay");
    public static final Identifier SCOREBOARD_SIDEBAR = Identifier.withDefaultNamespace("scoreboard_sidebar");
    public static final Identifier OVERLAY_MESSAGE = Identifier.withDefaultNamespace("overlay_message");
    public static final Identifier TITLE = Identifier.withDefaultNamespace("title");
    public static final Identifier CHAT = Identifier.withDefaultNamespace("chat");
    public static final Identifier TAB_LIST = Identifier.withDefaultNamespace("tab_list");
    public static final Identifier SUBTITLE_OVERLAY = Identifier.withDefaultNamespace("subtitle_overlay");

    // Fabric has no marker element after the camera decorations; the crosshair is the closest equivalent.
    private static final Map<Identifier, Identifier> TO_FABRIC = Map.ofEntries(Map.entry(CAMERA_OVERLAYS, VanillaHudElements.MISC_OVERLAYS), Map.entry(CROSSHAIR, VanillaHudElements.CROSSHAIR),
            Map.entry(AFTER_CAMERA_DECORATIONS, VanillaHudElements.CROSSHAIR), Map.entry(HOTBAR, VanillaHudElements.HOTBAR), Map.entry(PLAYER_HEALTH, VanillaHudElements.HEALTH_BAR),
            Map.entry(ARMOR_LEVEL, VanillaHudElements.ARMOR_BAR), Map.entry(FOOD_LEVEL, VanillaHudElements.FOOD_BAR), Map.entry(VEHICLE_HEALTH, VanillaHudElements.MOUNT_HEALTH),
            Map.entry(AIR_LEVEL, VanillaHudElements.AIR_BAR), Map.entry(CONTEXTUAL_INFO_BAR_BACKGROUND, VanillaHudElements.INFO_BAR), Map.entry(EXPERIENCE_LEVEL, VanillaHudElements.EXPERIENCE_LEVEL),
            Map.entry(CONTEXTUAL_INFO_BAR, VanillaHudElements.INFO_BAR_FOREGROUND), Map.entry(SELECTED_ITEM_NAME, VanillaHudElements.HELD_ITEM_TOOLTIP),
            Map.entry(SPECTATOR_TOOLTIP, VanillaHudElements.SPECTATOR_TOOLTIP), Map.entry(EFFECTS, VanillaHudElements.MOB_EFFECTS), Map.entry(BOSS_OVERLAY, VanillaHudElements.BOSS_BAR),
            Map.entry(SLEEP_OVERLAY, VanillaHudElements.SLEEP), Map.entry(DEMO_OVERLAY, VanillaHudElements.DEMO_TIMER), Map.entry(SCOREBOARD_SIDEBAR, VanillaHudElements.SCOREBOARD),
            Map.entry(OVERLAY_MESSAGE, VanillaHudElements.OVERLAY_MESSAGE), Map.entry(TITLE, VanillaHudElements.TITLE_AND_SUBTITLE), Map.entry(CHAT, VanillaHudElements.CHAT),
            Map.entry(TAB_LIST, VanillaHudElements.PLAYER_LIST), Map.entry(SUBTITLE_OVERLAY, VanillaHudElements.SUBTITLES));

    private VanillaGuiLayers() {}

    /** Translates a NeoForge vanilla layer id to the Fabric HUD element id; other ids are returned unchanged. */
    public static Identifier toFabric(Identifier id) {
        return TO_FABRIC.getOrDefault(id, id);
    }
}
