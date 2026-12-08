package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkMap.class)
abstract class ChunkMapMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "updateChunkScheduling", at = @At("TAIL"))
    private void thaumaturge$ticketLevelUpdated(long node, int newLevel, @Nullable ChunkHolder chunk, int oldLevel, CallbackInfoReturnable<ChunkHolder> cir) {
        EventHooks.fireChunkTicketLevelUpdated(this.level, node, oldLevel, newLevel, cir.getReturnValue());
    }
}
