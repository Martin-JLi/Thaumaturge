package com.leclowndu93150.thaumaturge.platform.extensions;

import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/**
 * Contract between {@link IPlayerExtension#openMenu(MenuProvider, Consumer)} and NeoForge-style menu types
 * ({@code IMenuTypeExtension.create}, owned by the common layer): the extra data written by the server is shipped as
 * a raw {@code byte[]} through Fabric's extended menu packet. Menu types created with {@code IMenuTypeExtension.create}
 * must therefore be {@code ExtendedMenuType<T, byte[]>} using {@link #STREAM_CODEC}, and decode with {@link #toBuffer}.
 */
public final class MenuExtraData {
    public static final StreamCodec<RegistryFriendlyByteBuf, byte[]> STREAM_CODEC = ByteBufCodecs.BYTE_ARRAY.cast();

    private MenuExtraData() {}

    /** Wraps raw extra data into a buffer for the client-side menu factory. */
    public static RegistryFriendlyByteBuf toBuffer(byte[] data, RegistryAccess registryAccess) {
        return new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), registryAccess);
    }

    public static ExtendedMenuProvider<byte[]> wrap(MenuProvider provider, @Nullable Consumer<RegistryFriendlyByteBuf> writer) {
        return new Provider(provider, writer);
    }

    private record Provider(MenuProvider delegate, @Nullable Consumer<RegistryFriendlyByteBuf> writer) implements ExtendedMenuProvider<byte[]> {
        @Override
        public byte[] getScreenOpeningData(ServerPlayer player) {
            if (this.writer == null) {
                return new byte[0];
            }
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
            try {
                this.writer.accept(buf);
                byte[] bytes = new byte[buf.readableBytes()];
                buf.readBytes(bytes);
                return bytes;
            } finally {
                buf.release();
            }
        }

        @Override
        public Component getDisplayName() {
            return this.delegate.getDisplayName();
        }

        @Override
        public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
            return this.delegate.createMenu(containerId, inventory, player);
        }

        @Override
        public boolean shouldCloseCurrentScreen() {
            return this.delegate.shouldCloseCurrentScreen();
        }
    }
}
