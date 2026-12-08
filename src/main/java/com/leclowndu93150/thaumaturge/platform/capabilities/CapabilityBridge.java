package com.leclowndu93150.thaumaturge.platform.capabilities;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.mixin.transfer.AbstractHorseAccessor;
import com.leclowndu93150.thaumaturge.platform.neoforge.capabilities.Capabilities;
import com.leclowndu93150.thaumaturge.platform.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.VanillaFluidTypes;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.CombinedResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.ResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.EquipmentResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.ItemAccessContext;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.ResourceHandlerStorage;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.StorageResourceHandler;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.VanillaContainerWrapper;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.PlayerInventoryStorage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Posts {@link RegisterCapabilitiesEvent} and connects the NeoForge item/fluid capabilities with Fabric's transfer API:
 * <ul>
 * <li>Thaumaturge block providers for {@code Capabilities.Item/Fluid.BLOCK} are also registered on
 * {@link ItemStorage#SIDED} / {@link FluidStorage#SIDED} (wrapped as Fabric storages), so hoppers and other mods see them.</li>
 * <li>Queries of those capabilities on non-Thaumaturge blocks fall back to the Fabric lookups (vanilla containers,
 * cauldrons, other mods), wrapped as resource handlers. Thaumaturge's own blocks only expose what they registered, as
 * on NeoForge.</li>
 * <li>{@code Capabilities.Item/Fluid.ITEM} fall back to {@link ItemStorage#ITEM} / {@link FluidStorage#ITEM} (buckets,
 * shulker boxes, bundles, other mods' items).</li>
 * <li>NeoForge's vanilla entity item handlers ({@code Capabilities.Item.ENTITY}) are registered here.</li>
 * </ul>
 */
public final class CapabilityBridge {
    private CapabilityBridge() {}

    public static void init() {
        VanillaFluidTypes.register();
        RegisterCapabilitiesEvent event = new RegisterCapabilitiesEvent();
        registerVanillaProviders(event);
        ModLoader.postEvent(event);
        registerFallbackVanillaProviders(event);
        bridgeToFabric();
        bridgeFromFabric();
    }

    private static boolean isOwnBlock(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(TTIds.MODID);
    }

    private static void bridgeToFabric() {
        for (Block block : Capabilities.Item.BLOCK.registeredBlocks()) {
            ItemStorage.SIDED
                    .registerForBlocks((level, pos, state, blockEntity, side) -> ResourceHandlerStorage.ofItems(Capabilities.Item.BLOCK.getFromProviders(level, pos, state, blockEntity, side)), block);
        }
        for (Block block : Capabilities.Fluid.BLOCK.registeredBlocks()) {
            FluidStorage.SIDED.registerForBlocks(
                    (level, pos, state, blockEntity, side) -> ResourceHandlerStorage.ofFluids(Capabilities.Fluid.BLOCK.getFromProviders(level, pos, state, blockEntity, side)), block);
        }
    }

    private static void bridgeFromFabric() {
        Capabilities.Item.BLOCK.lookup()
                .registerFallback((level, pos, state, blockEntity, side) -> isOwnBlock(state) ? null : StorageResourceHandler.ofItems(ItemStorage.SIDED.find(level, pos, state, blockEntity, side)));
        Capabilities.Fluid.BLOCK.lookup()
                .registerFallback((level, pos, state, blockEntity, side) -> isOwnBlock(state) ? null : StorageResourceHandler.ofFluids(FluidStorage.SIDED.find(level, pos, state, blockEntity, side)));
        Capabilities.Item.ITEM.lookup().registerFallback((stack, access) -> StorageResourceHandler.ofItems(ItemStorage.ITEM.find(stack, ItemAccessContext.of(access))));
        Capabilities.Fluid.ITEM.lookup().registerFallback((stack, access) -> StorageResourceHandler.ofFluids(FluidStorage.ITEM.find(stack, ItemAccessContext.of(access))));
    }

    private static void registerVanillaProviders(RegisterCapabilitiesEvent event) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            event.registerEntity(Capabilities.Item.ENTITY, type,
                    (entity, context) -> entity instanceof ContainerEntity && entity instanceof Container container ? VanillaContainerWrapper.of(container) : null);
            event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, type,
                    (entity, side) -> entity instanceof ContainerEntity && entity instanceof Container container ? VanillaContainerWrapper.of(container) : null);
        }
        event.registerEntity(Capabilities.Item.ENTITY, EntityTypes.PLAYER, (player, context) -> StorageResourceHandler.ofItems(PlayerInventoryStorage.of((Player) player)));
    }

    private static void registerFallbackVanillaProviders(RegisterCapabilitiesEvent event) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            event.registerEntity(Capabilities.Item.ENTITY, type, (entity, context) -> {
                if (entity instanceof AbstractHorse horse) {
                    return VanillaContainerWrapper.of(((AbstractHorseAccessor) horse).thaumaturge$getInventory());
                }
                if (entity instanceof LivingEntity living) {
                    ResourceHandler<ItemResource> hands = new EquipmentResourceHandler(living, EquipmentSlot.Type.HAND);
                    ResourceHandler<ItemResource> armor = new EquipmentResourceHandler(living, EquipmentSlot.Type.HUMANOID_ARMOR);
                    return new CombinedResourceHandler<>(hands, armor);
                }
                return null;
            });
        }
    }
}
