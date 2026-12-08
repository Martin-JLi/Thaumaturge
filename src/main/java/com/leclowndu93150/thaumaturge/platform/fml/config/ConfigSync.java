package com.leclowndu93150.thaumaturge.platform.fml.config;

import com.leclowndu93150.thaumaturge.platform.common.CommonBridge;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.fml.event.config.ModConfigEvent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

/**
 * SERVER configs: loaded per world from {@code <world>/serverconfig/} when the server starts and unloaded when it
 * stops; sent to remote clients during the configuration phase and re-sent when they change, as NeoForge's ConfigSync.
 */
public final class ConfigSync {
    private ConfigSync() {}

    public static void init() {
        PayloadTypeRegistry.clientboundConfiguration().register(ConfigFilePayload.TYPE, ConfigFilePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ConfigFilePayload.TYPE, ConfigFilePayload.STREAM_CODEC);

        ServerLifecycleEvents.SERVER_STARTING.register(server -> ConfigTracker.loadConfigs(ModConfig.Type.SERVER, server.getWorldPath(LevelResource.ROOT).resolve("serverconfig")));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ConfigTracker.unloadConfigs(ModConfig.Type.SERVER));

        ServerConfigurationConnectionEvents.CONFIGURE.register((listener, server) -> {
            Connection connection = listener.getPacketContext().get(PacketContext.CONNECTION);
            if (connection == null || connection.isMemoryConnection() || !ServerConfigurationNetworking.canSend(listener, ConfigFilePayload.TYPE)) {
                return;
            }
            for (ModConfig config : ConfigTracker.getConfigs(ModConfig.Type.SERVER)) {
                byte[] data = ConfigTracker.serialize(config);
                if (data != null) {
                    ServerConfigurationNetworking.send(listener, new ConfigFilePayload(config.getFileName(), data));
                }
            }
        });

        ModLoader.MOD_BUS.addListener(ModConfigEvent.Reloading.class, event -> {
            ModConfig config = event.getConfig();
            LoadedConfig loaded = config.getLoadedConfig();
            MinecraftServer server = CommonBridge.currentServer();
            if (config.getType() != ModConfig.Type.SERVER || loaded == null || loaded.path() == null || server == null) {
                return; // in-memory configs were received from a server and are never re-sent
            }
            byte[] data = ConfigTracker.serialize(config);
            if (data != null) {
                server.execute(() -> {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        Connection connection = player.getPacketContext().get(PacketContext.CONNECTION);
                        if (connection != null && !connection.isMemoryConnection() && ServerPlayNetworking.canSend(player, ConfigFilePayload.TYPE)) {
                            ServerPlayNetworking.send(player, new ConfigFilePayload(config.getFileName(), data));
                        }
                    }
                });
            }
        });
    }

    public record ConfigFilePayload(String fileName, byte[] contents) implements CustomPacketPayload {
        public static final Type<ConfigFilePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("thaumaturge", "neoforge/config_file"));
        public static final StreamCodec<FriendlyByteBuf, ConfigFilePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ConfigFilePayload::fileName, ByteBufCodecs.BYTE_ARRAY,
                ConfigFilePayload::contents, ConfigFilePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
