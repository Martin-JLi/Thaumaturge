package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    /** NeoForge {@code Player.PERSISTED_NBT_TAG}: the part of the persistent data kept across respawns. */
    private static final String PERSISTED_NBT_TAG = "PlayerPersisted";

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void thaumaturge$copyPersistedData(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        CompoundTag old = oldPlayer.getPersistentData();
        if (old.contains(PERSISTED_NBT_TAG)) {
            ((ServerPlayer) (Object) this).getPersistentData().put(PERSISTED_NBT_TAG, old.get(PERSISTED_NBT_TAG));
        }
    }
}
