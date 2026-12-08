package com.leclowndu93150.thaumaturge.client.render.crystal;

import com.leclowndu93150.thaumaturge.client.model.mesh.TTMeshPart;
import com.leclowndu93150.thaumaturge.client.model.mesh.TTMeshQuadBaker;
import com.mojang.blaze3d.platform.Transparency;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import org.joml.Matrix4f;

public final class CrystalQuadBaker {
    private static final int CRYSTAL_LIGHT_EMISSION = 15;

    private CrystalQuadBaker() {}

    public static void bakePart(TTMeshPart part, Baked baked, int tintIndex, Matrix4f transform, List<BakedQuad> output) {
        BakedQuad.MaterialInfo base = BakedQuad.MaterialInfo.of(baked, Transparency.TRANSPARENT, tintIndex, Direction.UP, CRYSTAL_LIGHT_EMISSION);
        // Unshaded (26.1 shade=false): the UP face carries full cardinal brightness. Block-atlas item sheet as before.
        BakedQuad.MaterialInfo info = new BakedQuad.MaterialInfo(base.sprite(), ChunkSectionLayer.CUTOUT, Sheets.cutoutBlockItemSheet(), Sheets.cutoutBlockItemGlintSheet(),
                Sheets.cutoutBlockItemGlintSpecialSheet(), tintIndex, Direction.UP, CRYSTAL_LIGHT_EMISSION);
        TTMeshQuadBaker.bakePart(part, baked, tintIndex, transform, info, output);
    }
}
