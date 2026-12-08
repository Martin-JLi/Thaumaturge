package com.leclowndu93150.thaumaturge.platform.events;

import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.mixin.events.AttributeSupplierBuilderAccessor;
import com.leclowndu93150.thaumaturge.platform.mixin.events.SpawnPlacementsAccessor;
import com.leclowndu93150.thaumaturge.platform.mixin.events.SpawnPlacementsDataAccessor;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.RegisterCommandsEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.EntityAttributeCreationEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.EntityAttributeModificationEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.ChunkEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.LevelEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.server.ServerAboutToStartEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.server.ServerStartedEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.server.ServerStoppedEvent;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.jspecify.annotations.Nullable;

/**
 * Wires NeoForge game events (and the entity-related mod-bus registration events) onto Fabric.
 * Most events are fired from mixins in {@code platform.mixin.events}; this class handles the ones that map
 * exactly onto Fabric API callbacks.
 */
public final class GameEventBridge {
    private static @Nullable MinecraftServer currentServer;
    /** Set by ReloadableServerResourcesMixin just before Fabric's server-side TAGS_LOADED fires. */
    public static net.minecraft.server.@Nullable ReloadableServerResources pendingServerResources;

    private GameEventBridge() {}

    /** The running server, or null. Mirrors NeoForge's {@code ServerLifecycleHooks.getCurrentServer()}. */
    public static @Nullable MinecraftServer currentServer() {
        return currentServer;
    }

    public static void init() {
        // Server lifecycle
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            currentServer = server;
            NeoForge.EVENT_BUS.post(new ServerAboutToStartEvent(server));
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> NeoForge.EVENT_BUS.post(new ServerStartedEvent(server)));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            NeoForge.EVENT_BUS.post(new ServerStoppedEvent(server));
            currentServer = null;
        });

        // Commands: Fabric fires this at the end of the Commands constructor, exactly like NeoForge.
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(dispatcher, selection, buildContext)));

        // Server tag reload -> TagsUpdatedEvent.ServerDataLoad (client side is handled in GameEventClientBridge)
        net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> {
            if (!client && pendingServerResources != null) {
                NeoForge.EVENT_BUS.post(new com.leclowndu93150.thaumaturge.platform.neoforge.event.TagsUpdatedEvent.ServerDataLoad(pendingServerResources, registries));
                pendingServerResources = null;
            }
        });

        // Server levels and chunks
        ServerLevelEvents.LOAD.register((server, level) -> NeoForge.EVENT_BUS.post(new LevelEvent.Load(level)));
        ServerLevelEvents.UNLOAD.register((server, level) -> NeoForge.EVENT_BUS.post(new LevelEvent.Unload(level)));
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> NeoForge.EVENT_BUS.post(new ChunkEvent.Load(chunk, generated)));
        ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> NeoForge.EVENT_BUS.post(new ChunkEvent.Unload(chunk)));

        // Item lifespan is owned by the extension layer (ItemEntity#lifespan); it consults this hook on expiry.
        com.leclowndu93150.thaumaturge.platform.extensions.ExtensionHooks.itemExpireHandler = com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks::onItemExpire;

        // Mod-bus registration events
        postAttributeCreation();
        FabricDefaultAttributeRegistry.MODIFY.register(GameEventBridge::postAttributeModification);
        postSpawnPlacements();

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            GameEventClientBridge.init();
        }
    }

    private static void postAttributeCreation() {
        Map<EntityType<? extends LivingEntity>, AttributeSupplier> created = new HashMap<>();
        ModLoader.postEvent(new EntityAttributeCreationEvent(created));
        created.forEach(FabricDefaultAttributeRegistry::register);
    }

    private static void postAttributeModification(FabricDefaultAttributeRegistry.ModifyContext context) {
        Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> modified = new HashMap<>();
        ModLoader.postEvent(new EntityAttributeModificationEvent(modified));
        modified.forEach((type, additions) -> context.modify(type, (t, builder) -> {
            for (AttributeInstance instance : ((AttributeSupplierBuilderAccessor) additions).thaumaturge$getBuilder().buildKeepingLast().values()) {
                builder.add(instance.getAttribute(), instance.getBaseValue());
            }
        }));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void postSpawnPlacements() {
        Map<EntityType<?>, Object> data = SpawnPlacementsAccessor.thaumaturge$getDataByType();
        Map<EntityType<?>, RegisterSpawnPlacementsEvent.MergedSpawnPredicate<?>> merged = new HashMap<>();
        data.forEach((type, entry) -> merged.put(type, new RegisterSpawnPlacementsEvent.MergedSpawnPredicate(((SpawnPlacementsDataAccessor) entry).thaumaturge$getPredicate(),
                ((SpawnPlacementsDataAccessor) entry).thaumaturge$getPlacement(), ((SpawnPlacementsDataAccessor) entry).thaumaturge$getHeightMap())));
        ModLoader.postEvent(new RegisterSpawnPlacementsEvent(merged));
        merged.forEach((type, predicate) -> {
            data.remove(type);
            SpawnPlacements.register((EntityType) type, predicate.getSpawnType(), predicate.getHeightmapType(), (SpawnPlacements.SpawnPredicate) predicate.build());
        });
    }
}
