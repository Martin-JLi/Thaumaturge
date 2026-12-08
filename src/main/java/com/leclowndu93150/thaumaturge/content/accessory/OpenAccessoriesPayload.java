package com.leclowndu93150.thaumaturge.content.accessory;

import com.leclowndu93150.thaumaturge.TTIds;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client request to open the accessory screen. */
public record OpenAccessoriesPayload() implements CustomPacketPayload {
    public static final OpenAccessoriesPayload INSTANCE = new OpenAccessoriesPayload();
    public static final Type<OpenAccessoriesPayload> TYPE = new Type<>(TTIds.rl("open_accessories"));
    public static final StreamCodec<ByteBuf, OpenAccessoriesPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
