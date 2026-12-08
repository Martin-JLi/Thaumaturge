package com.leclowndu93150.thaumaturge.platform.neoforge.common.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.MenuExtraData;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge menu types whose client factory receives extra data written by the server. Backed by Fabric's
 * {@link ExtendedMenuType} with the raw extra-data bytes as opening data ({@link MenuExtraData}); the injected
 * {@code Player#openMenu(provider, writer)} sends them.
 */
public interface IMenuTypeExtension {
    static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
        return new ExtendedMenuType<>((id, inv, data) -> factory.create(id, inv, MenuExtraData.toBuffer(data, inv.player.registryAccess())), MenuExtraData.STREAM_CODEC);
    }

    /** NeoForge's {@code IContainerFactory}. */
    @FunctionalInterface
    interface IContainerFactory<T extends AbstractContainerMenu> extends MenuType.MenuSupplier<T> {
        T create(int windowId, Inventory inv, @Nullable RegistryFriendlyByteBuf data);

        @Override
        default T create(int windowId, Inventory inv) {
            return create(windowId, inv, null);
        }
    }
}
