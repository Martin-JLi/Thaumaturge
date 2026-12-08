package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
    /** NeoForge: modded boots may allow walking on powder snow ({@code IItemExtension#canWalkOnPowderedSnow}). */
    @WrapOperation(method = "canEntityWalkOnPowderSnow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private static boolean thaumaturge$canWalkOnPowderedSnow(ItemStack boots, Object leatherBoots, Operation<Boolean> original, @Local(argsOnly = true) Entity entity) {
        return entity instanceof LivingEntity living ? boots.canWalkOnPowderedSnow(living) : original.call(boots, leatherBoots);
    }
}
