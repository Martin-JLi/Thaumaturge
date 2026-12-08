package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IDyeColorExtension;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DyeColor.class)
public abstract class DyeColorMixin implements IDyeColorExtension {}
