package com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * Injected into {@code BlockEntityRenderer}: the bounding box used to frustum-cull the renderer (NeoForge 26.3 moved
 * this from {@code BlockEntity} to the renderer). Used by {@code platform.mixin.client.LevelExtractorMixin}.
 */
public interface IBlockEntityRendererExtension<T extends BlockEntity> {
    default AABB getRenderBoundingBox(T blockEntity) {
        return new AABB(blockEntity.getBlockPos());
    }
}
