package com.leclowndu93150.thaumaturge.platform.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;

public final class FakePlayerFactory {
    private static final GameProfile MINECRAFT = new GameProfile(UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE77"), "[Minecraft]");
    private static final Map<Key, FakePlayer> PLAYERS = new ConcurrentHashMap<>();

    private FakePlayerFactory() {}

    public static FakePlayer getMinecraft(ServerLevel level) {
        return get(level, MINECRAFT);
    }

    public static FakePlayer get(ServerLevel level, GameProfile profile) {
        return PLAYERS.computeIfAbsent(new Key(level, profile), key -> new FakePlayer(key.level(), key.profile()));
    }

    public static void unloadLevel(ServerLevel level) {
        PLAYERS.keySet().removeIf(key -> key.level() == level);
    }

    private record Key(ServerLevel level, GameProfile profile) {
    }
}
