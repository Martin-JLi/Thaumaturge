package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.events.DamagePipeline;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Player.class, priority = 900)
abstract class PlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void thaumaturge$tickPre(CallbackInfo ci) {
        EventHooks.firePlayerTickPre((Player) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void thaumaturge$tickPost(CallbackInfo ci) {
        EventHooks.firePlayerTickPost((Player) (Object) this);
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$attackEntity(Entity entity, CallbackInfo ci) {
        if (!CommonHooks.onPlayerAttackTarget((Player) (Object) this, entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "interactOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
    private void thaumaturge$entityInteract(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult cancelResult = CommonHooks.onInteractEntity((Player) (Object) this, entity, hand, location);
        if (cancelResult != null) {
            cir.setReturnValue(cancelResult);
        }
    }

    @Inject(method = "stopSleepInBed", at = @At("HEAD"))
    private void thaumaturge$wakeUp(boolean forcefulWakeUp, boolean updateLevelList, CallbackInfo ci) {
        EventHooks.onPlayerWakeup((Player) (Object) this, forcefulWakeUp, updateLevelList);
    }

    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float thaumaturge$armorReduction(float after, @Local(argsOnly = true) DamageSource source, @Local(argsOnly = true) float before) {
        return DamagePipeline.afterArmor((Player) (Object) this, source, before, after);
    }

    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float thaumaturge$magicReductionAndPre(float after, @Local(argsOnly = true) DamageSource source, @Local(argsOnly = true) float before) {
        return DamagePipeline.afterMagicAndPre((Player) (Object) this, source, before, after);
    }
}
