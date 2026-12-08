package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import com.leclowndu93150.thaumaturge.platform.mixin.transfer.BlockEntityTypeAccessor;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;

/** Mod-bus event to register capability providers. Posted once during common init by {@code CapabilityBridge}. */
public class RegisterCapabilitiesEvent extends Event implements IModBusEvent {
    public RegisterCapabilitiesEvent() {}

    public <T, C extends @Nullable Object> void registerBlock(BlockCapability<T, C> capability, IBlockCapabilityProvider<T, C> provider, Block... blocks) {
        Objects.requireNonNull(provider);
        if (blocks.length == 0)
            throw new IllegalArgumentException("Must register at least one block");
        for (Block block : blocks) {
            capability.addProvider(Objects.requireNonNull(block), provider);
        }
    }

    @SuppressWarnings("unchecked")
    public <T, C extends @Nullable Object, BE extends BlockEntity> void registerBlockEntity(BlockCapability<T, C> capability, BlockEntityType<BE> blockEntityType, ICapabilityProvider<? super BE, C, T> provider) {
        Objects.requireNonNull(provider);
        IBlockCapabilityProvider<T, C> adapted = (level, pos, state, blockEntity, context) -> {
            if (blockEntity == null || blockEntity.getType() != blockEntityType)
                return null;
            return provider.getCapability((BE) blockEntity, context);
        };
        for (Block block : ((BlockEntityTypeAccessor) blockEntityType).thaumaturge$getValidBlocks()) {
            capability.addProvider(Objects.requireNonNull(block), adapted);
        }
    }

    public boolean isBlockRegistered(BlockCapability<?, ?> capability, Block block) {
        return capability.hasProviders(Objects.requireNonNull(block));
    }

    /** No-op: NeoForge's capability proxying has no Fabric equivalent. */
    public void setProxyable(BlockCapability<?, ?> capability) {}

    /** No-op: NeoForge's capability proxying has no Fabric equivalent. */
    public void setNonProxyable(BlockCapability<?, ?> capability) {}

    @SuppressWarnings("unchecked")
    public <T, C extends @Nullable Object, E extends Entity> void registerEntity(EntityCapability<T, C> capability, EntityType<E> entityType, ICapabilityProvider<? super E, C, T> provider) {
        Objects.requireNonNull(provider);
        capability.addProvider(entityType, (ICapabilityProvider<Entity, C, T>) provider);
    }

    public boolean isEntityRegistered(EntityCapability<?, ?> capability, EntityType<?> entityType) {
        return capability.hasProviders(Objects.requireNonNull(entityType));
    }

    public <T, C extends @Nullable Object> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider, ItemLike... items) {
        Objects.requireNonNull(provider);
        if (items.length == 0)
            throw new IllegalArgumentException("Must register at least one item");
        for (ItemLike itemLike : items) {
            capability.addProvider(Objects.requireNonNull(itemLike.asItem()), provider);
        }
    }

    public boolean isItemRegistered(ItemCapability<?, ?> capability, Item item) {
        return capability.hasProviders(Objects.requireNonNull(item));
    }
}
