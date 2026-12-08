package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IItemExtension;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Item.class)
public abstract class ItemMixin implements IItemExtension {}
