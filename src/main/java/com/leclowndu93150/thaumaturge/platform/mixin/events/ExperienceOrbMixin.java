package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.PlayerXpEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    @Inject(method = "playerTouch", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;takeXpDelay:I", opcode = org.objectweb.asm.Opcodes.PUTFIELD), cancellable = true)
    private void thaumaturge$pickupXp(Player player, CallbackInfo ci) {
        if (NeoForge.EVENT_BUS.post(new PlayerXpEvent.PickupXp(player, (ExperienceOrb) (Object) this)).isCanceled()) {
            ci.cancel();
        }
    }
}
