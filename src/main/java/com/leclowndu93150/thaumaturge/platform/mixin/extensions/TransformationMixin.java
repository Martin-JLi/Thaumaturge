package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.ITransformationExtension;
import com.mojang.math.Transformation;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Transformation.class)
public abstract class TransformationMixin implements ITransformationExtension {}
