package com.leclowndu93150.thaumaturge.platform.neoforge.network.payload;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.neoforge.entity.IEntityWithComplexSpawn;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/** Carries {@link IEntityWithComplexSpawn} spawn data; sent in the entity pairing bundle after the add-entity packet. */
public record AdvancedAddEntityPayload(int entityId, byte[] customPayload) implements CustomPacketPayload {
    public static final Type<AdvancedAddEntityPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(TTIds.MODID, "advanced_add_entity"));
    public static final StreamCodec<FriendlyByteBuf, AdvancedAddEntityPayload> STREAM_CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeVarInt(payload.entityId());
        buf.writeByteArray(payload.customPayload());
    }, buf -> new AdvancedAddEntityPayload(buf.readVarInt(), buf.readByteArray()));

    public AdvancedAddEntityPayload(Entity entity) {
        this(entity.getId(), writeCustomData(entity));
    }

    private static byte[] writeCustomData(Entity entity) {
        if (!(entity instanceof IEntityWithComplexSpawn complexSpawn)) {
            return new byte[0];
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), entity.registryAccess());
        try {
            complexSpawn.writeSpawnData(buf);
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        } finally {
            buf.release();
        }
    }

    @Override
    public Type<AdvancedAddEntityPayload> type() {
        return TYPE;
    }
}
