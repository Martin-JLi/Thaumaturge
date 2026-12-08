package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

/**
 * Syncs data maps registered with a network codec to clients on join and after each reload (Fabric's
 * SYNC_DATA_PACK_CONTENTS, NeoForge's OnDatapackSyncEvent). Like NeoForge, nothing is sent over in-memory
 * connections. The client replaces all data maps of a synced registry and posts {@code DataMapsUpdatedEvent} with
 * {@code CLIENT_SYNC}.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DataMapSync {
    private static final Logger LOGGER = LogUtils.getLogger();

    private DataMapSync() {}

    public static void init() {
        PayloadTypeRegistry.clientboundPlay().register(Payload.TYPE, Payload.STREAM_CODEC);
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> sync(player));
    }

    private static void sync(ServerPlayer player) {
        Connection connection = player.getPacketContext().get(PacketContext.CONNECTION);
        if (connection == null || connection.isMemoryConnection() || !ServerPlayNetworking.canSend(player, Payload.TYPE)) {
            return;
        }
        RegistryOps<Tag> ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        DataMapStore.types().forEach((registry, types) -> {
            Map<Identifier, Tag> encoded = new HashMap<>();
            for (DataMapType<?, ?> type : types.values()) {
                if (type.networkCodec() == null) {
                    continue;
                }
                Codec codec = Codec.unboundedMap(ResourceKey.codec((ResourceKey) registry), type.networkCodec());
                codec.encodeStart(ops, DataMapStore.getMap((DataMapType) type)).resultOrPartial(error -> LOGGER.error("Failed to encode data map {}: {}", type.id(), error))
                        .ifPresent(tag -> encoded.put(type.id(), (Tag) tag));
            }
            if (!encoded.isEmpty()) {
                ServerPlayNetworking.send(player, new Payload(registry.identifier(), encoded));
            }
        });
    }

    /** Client side: installs received data maps. */
    public static void receive(Payload payload, RegistryAccess registries) {
        ResourceKey<? extends Registry<?>> registryKey = ResourceKey.createRegistryKey(payload.registry());
        var registry = registries.lookup((ResourceKey) registryKey);
        if (registry.isEmpty()) {
            return;
        }
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> maps = new IdentityHashMap<>();
        payload.maps().forEach((id, tag) -> {
            DataMapType<?, ?> type = DataMapStore.getType((ResourceKey) registryKey, id);
            if (type == null || type.networkCodec() == null) {
                return;
            }
            Codec codec = Codec.unboundedMap(ResourceKey.codec((ResourceKey) registryKey), type.networkCodec());
            codec.parse(ops, tag).resultOrPartial(error -> LOGGER.error("Failed to decode data map {}: {}", id, error)).ifPresent(map -> maps.put(type, (Map<ResourceKey<?>, ?>) map));
        });
        DataMapStore.setAll(registryKey, maps);
        NeoForge.EVENT_BUS.post(new DataMapsUpdatedEvent(registries, (Registry<?>) registry.get(), DataMapsUpdatedEvent.UpdateCause.CLIENT_SYNC));
        FuelAndStrippingBridge.afterDataMapsApplied();
    }

    public record Payload(Identifier registry, Map<Identifier, Tag> maps) implements CustomPacketPayload {
        public static final Type<Payload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("thaumaturge", "neoforge/registry_data_map_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Payload> STREAM_CODEC = StreamCodec.composite(Identifier.STREAM_CODEC, Payload::registry,
                ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.TAG), Payload::maps, Payload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
