package com.leclowndu93150.thaumaturge.client.equipment;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

public final class ArmorTrimColors {
    private static final int UNTINTED = -1;
    /** The grey crystal palette shared by every essentia crystal trim material (see {@code TTTrimBootstrap}). */
    private static final Identifier ESSENTIA_CRYSTAL_PALETTE = TTIds.rl("trim/essentia_crystal");

    private ArmorTrimColors() {}

    public static int of(Holder<TrimMaterial> material) {
        TrimMaterial value = material.value();
        if (!value.paletteId().equals(ESSENTIA_CRYSTAL_PALETTE)) {
            return UNTINTED;
        }
        TextColor color = value.description().getStyle().getColor();
        return color == null ? UNTINTED : ARGB.opaque(color.getValue());
    }
}
