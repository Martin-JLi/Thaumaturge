package com.leclowndu93150.thaumaturge.platform.extensions;

import java.util.OptionalInt;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** Subset of NeoForge's {@code IPlayerExtension}, injected into {@link Player}. */
public interface IPlayerExtension {
    private Player self() {
        return (Player) this;
    }

    default OptionalInt openMenu(@Nullable MenuProvider menuProvider, BlockPos pos) {
        return openMenu(menuProvider, buf -> buf.writeBlockPos(pos));
    }

    /**
     * Opens a menu whose client-side instance receives extra data. On Fabric this goes through an
     * {@link net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider}; see {@link MenuExtraData} for the contract the
     * menu type must follow. Does nothing on the client, like NeoForge.
     */
    default OptionalInt openMenu(@Nullable MenuProvider menuProvider, @Nullable Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (menuProvider == null || !(self() instanceof ServerPlayer player)) {
            return OptionalInt.empty();
        }
        return player.openMenu(MenuExtraData.wrap(menuProvider, extraDataWriter));
    }

    /** Differs from NeoForge: there is no {@code CREATIVE_FLIGHT} attribute on Fabric, only the ability flag counts. */
    default boolean mayFly() {
        return self().getAbilities().mayfly;
    }

    default boolean isFakePlayer() {
        return self() instanceof FakePlayer;
    }
}
