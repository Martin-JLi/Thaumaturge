package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IHolderExtension;
import net.minecraft.core.Holder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Holder.class)
public interface HolderMixin<T> extends IHolderExtension<T> {}
