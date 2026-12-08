package com.leclowndu93150.thaumaturge.client.equipment;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Per-equipment trim textures: armor whose model differs from the vanilla humanoid layout ships its own trim pattern
 * textures under {@code textures/trims/entity/<equipment asset>/<pattern>.png}. 26.3 paints trims through the
 * {@code PalettedTextureManager}, so this resolves the paletted base texture to use instead of the pattern's default.
 */
public final class ArmorTrimSprites {
    private static final String TRIM_TEXTURE_ROOT = "trims/entity/";

    private ArmorTrimSprites() {}

    public static Optional<Identifier> find(ArmorTrimSpriteKey key) {
        Identifier pattern = key.trim().pattern().value().assetId();
        Identifier equipment = key.equipmentAsset().identifier();
        Identifier base = equipment.withPath(TRIM_TEXTURE_ROOT + equipment.getPath() + "/" + pattern.getPath());
        Identifier file = base.withPath(path -> "textures/" + path + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(file).isPresent() ? Optional.of(base) : Optional.empty();
    }
}
