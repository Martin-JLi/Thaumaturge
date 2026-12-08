package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IPlayerExtension;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements IPlayerExtension {
    /**
     * Item half of NeoForge's {@code CommonHooks.onPlayerAttackTarget} (the {@code AttackEntityEvent} half belongs to the
     * events layer and fires before this).
     */
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$onLeftClickEntity(Entity entity, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        ItemStack stack = self.getWeaponItem();
        if (!stack.isEmpty() && stack.getItem().onLeftClickEntity(stack, self, entity)) {
            ci.cancel();
        }
    }
}
