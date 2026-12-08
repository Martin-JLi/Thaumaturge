package com.leclowndu93150.thaumaturge.platform.mixin.network;

import com.leclowndu93150.thaumaturge.platform.neoforge.entity.IEntityWithComplexSpawn;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.payload.AdvancedAddEntityPayload;
import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge: {@code IEntityExtension.sendPairingData} adds the complex-spawn payload right after the add-entity packet. */
@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {
    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "sendPairingData", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V", ordinal = 0, shift = At.Shift.AFTER))
    @SuppressWarnings("unchecked")
    private void thaumaturge$sendComplexSpawnData(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> broadcast, CallbackInfo ci) {
        if (this.entity instanceof IEntityWithComplexSpawn) {
            // The custom payload packet targets ClientCommonPacketListener (a supertype), which bundles accept.
            Packet<?> packet = ServerPlayNetworking.createClientboundPacket(new AdvancedAddEntityPayload(this.entity));
            broadcast.accept((Packet<ClientGamePacketListener>) packet);
        }
    }
}
