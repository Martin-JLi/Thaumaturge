package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.TypedInstanceDataExtension;
import net.minecraft.core.TypedInstance;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TypedInstance.class)
public interface TypedInstanceDataMixin<T> extends TypedInstanceDataExtension<T> {}
