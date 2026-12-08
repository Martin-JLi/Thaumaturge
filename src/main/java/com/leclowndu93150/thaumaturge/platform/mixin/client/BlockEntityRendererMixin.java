package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.IBlockEntityRendererExtension;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Makes the injected {@link IBlockEntityRendererExtension} exist at runtime. */
@Mixin(BlockEntityRenderer.class)
interface BlockEntityRendererMixin<T extends BlockEntity> extends IBlockEntityRendererExtension<T> {}
