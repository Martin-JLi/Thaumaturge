package com.leclowndu93150.thaumaturge.platform.common;

import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.fml.config.ConfigSync;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.FMLCommonSetupEvent;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.ParallelDispatchEvent;
import com.leclowndu93150.thaumaturge.platform.fml.loading.FMLEnvironment;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForgeMod;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.loot.LootModifierManager;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.loot.LootTableIdCondition;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.util.FakePlayerFactory;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.world.BiomeModifiers;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.DataMapLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.DataMapSync;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

public final class CommonBridge {
    private static volatile @Nullable MinecraftServer currentServer;

    private CommonBridge() {}

    /** Registration-style mod bus events and platform registrations (before networking and game events). */
    public static void registerEarly() {
        RegisterDataMapTypesEvent dataMaps = new RegisterDataMapTypesEvent();
        NeoForgeDataMaps.register(dataMaps);
        ModLoader.postEvent(dataMaps);

        NeoForgeMod.init();
        BiomeModifiers.init();
        Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, Identifier.fromNamespaceAndPath("thaumaturge", "loot_table_id"), LootTableIdCondition.CODEC);
        LootModifierManager.init();
        DataMapLoader.init();
        DataMapSync.init();
        ConfigSync.init();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
        ServerLevelEvents.UNLOAD.register((server, level) -> FakePlayerFactory.unloadLevel(level));

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            CommonClientBridge.init();
        }
    }

    /** NeoForge's common setup (COMMON/CLIENT configs are already loaded when registered). */
    public static void setup() {
        ParallelDispatchEvent.dispatch(new FMLCommonSetupEvent());
        if (FMLEnvironment.getDist() == Dist.DEDICATED_SERVER) {
            ParallelDispatchEvent.dispatch(new FMLDedicatedServerSetupEvent());
        }
    }

    /** The running server (integrated or dedicated), as NeoForge's {@code ServerLifecycleHooks.getCurrentServer()}. */
    public static @Nullable MinecraftServer currentServer() {
        return currentServer;
    }
}
