package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    /**
     * Equivalent of NeoForge's {@code NeoForgeEventHandler} cancelling {@code EntityJoinLevelEvent} for mobs whose spawn
     * was cancelled through {@code FinalizeSpawnEvent}.
     */
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$spawnCancelled(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Mob mob && mob.isSpawnCancelled()) {
            cir.setReturnValue(false);
        }
    }
}
