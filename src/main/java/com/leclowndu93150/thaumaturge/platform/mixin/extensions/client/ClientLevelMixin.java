package com.leclowndu93150.thaumaturge.platform.mixin.extensions.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "addEntity", at = @At("TAIL"))
    private void thaumaturge$onAddedToLevel(Entity entity, CallbackInfo ci) {
        entity.onAddedToLevel();
    }
}
