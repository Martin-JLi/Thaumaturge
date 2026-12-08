package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForgeMod;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge's creative flight attribute (added to players in NeoForgeMod.init) honoured where vanilla reads {@code mayfly}. */
@Mixin(Player.class)
public abstract class PlayerFlightMixin {
    @ModifyExpressionValue(method = {"causeFallDamage", "hasEnoughFoodToDoExhaustiveManoeuvres"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Abilities;mayfly:Z"))
    private boolean thaumaturge$creativeFlight(boolean mayfly) {
        return mayfly || NeoForgeMod.mayFly((Player) (Object) this);
    }
}
