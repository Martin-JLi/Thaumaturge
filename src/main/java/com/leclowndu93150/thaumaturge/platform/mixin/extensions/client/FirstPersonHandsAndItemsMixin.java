package com.leclowndu93150.thaumaturge.platform.mixin.extensions.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge {@code ClientHooks.shouldCauseReequipAnimation}: items may suppress the re-equip animation. */
@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin {
    @Unique
    private static int thaumaturge$slotMainHand;

    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private ItemStack offHandItem;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"))
    private void thaumaturge$decideSwap(LocalPlayer player, CallbackInfo ci, @Local(name = "nextMainHand") ItemStack nextMainHand, @Local(name = "nextOffHand") ItemStack nextOffHand, @Share("swapMain") LocalBooleanRef swapMain, @Share("swapOff") LocalBooleanRef swapOff) {
        boolean main = thaumaturge$shouldCauseReequipAnimation(this.mainHandItem, nextMainHand, player.getInventory().getSelectedSlot());
        boolean off = thaumaturge$shouldCauseReequipAnimation(this.offHandItem, nextOffHand, -1);
        if (!main && this.mainHandItem != nextMainHand) {
            this.mainHandItem = nextMainHand;
        }
        if (!off && this.offHandItem != nextOffHand) {
            this.offHandItem = nextOffHand;
        }
        swapMain.set(main);
        swapOff.set(off);
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), name = "mainHandTargetHeight")
    private float thaumaturge$mainTarget(float height, @Share("swapMain") LocalBooleanRef swapMain) {
        return swapMain.get() ? 0.0F : height;
    }

    @ModifyVariable(method = "tick", at = @At("STORE"), name = "offHandTargetHeight")
    private float thaumaturge$offTarget(float height, @Share("swapOff") LocalBooleanRef swapOff) {
        return swapOff.get() ? 0.0F : 1.0F;
    }

    @Unique
    private static boolean thaumaturge$shouldCauseReequipAnimation(ItemStack from, ItemStack to, int slot) {
        boolean fromInvalid = from.isEmpty();
        boolean toInvalid = to.isEmpty();
        if (fromInvalid && toInvalid) {
            return false;
        }
        if (fromInvalid || toInvalid) {
            return true;
        }
        boolean changed = false;
        if (slot != -1) {
            changed = slot != thaumaturge$slotMainHand;
            thaumaturge$slotMainHand = slot;
        }
        return from.getItem().shouldCauseReequipAnimation(from, to, changed);
    }
}
