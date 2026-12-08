package com.leclowndu93150.thaumaturge.platform.mixin.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.capabilities.IItemStackCapabilityExtension;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class ItemStackCapabilityMixin implements IItemStackCapabilityExtension {}
