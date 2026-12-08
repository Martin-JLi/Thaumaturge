package com.leclowndu93150.thaumaturge.platform.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

/**
 * NeoForge's fake player, built on Fabric's {@link net.fabricmc.fabric.api.entity.FakePlayer} so other Fabric mods
 * recognise it. Note: {@code instanceof} this class only matches Thaumaturge's fake players; use Fabric's class to
 * detect fake players of any mod.
 */
public class FakePlayer extends net.fabricmc.fabric.api.entity.FakePlayer {
    public FakePlayer(ServerLevel level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public boolean canHarmPlayer(Player player) {
        return false;
    }

    @Override
    public void die(DamageSource source) {}

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return false;
    }
}
