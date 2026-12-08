package com.leclowndu93150.thaumaturge.platform.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Block capability, backed by a Fabric {@link BlockApiLookup} with the same identifier, API class and context class,
 * so other Fabric mods can query Thaumaturge capabilities through {@code BlockApiLookup.get(...)}. NeoForge allows
 * several providers per block (first non-null result wins) while Fabric keeps one; one dispatching Fabric provider is
 * registered per block and holds the NeoForge provider list.
 */
public final class BlockCapability<T, C extends @Nullable Object> extends BaseCapability<T, C> {
    private static final Map<Identifier, BlockCapability<?, ?>> REGISTRY = new LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T, C extends @Nullable Object> BlockCapability<T, C> create(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        return (BlockCapability<T, C>) getOrCreate(REGISTRY, name, typeClass, contextClass, () -> new BlockCapability<>(name, typeClass, contextClass));
    }

    @SuppressWarnings("unchecked")
    public static <T> BlockCapability<T, @Nullable Void> createVoid(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, (Class<Void>) void.class);
    }

    public static <T> BlockCapability<T, @Nullable Direction> createSided(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    public static List<BlockCapability<?, ?>> getAll() {
        synchronized (REGISTRY) {
            return List.copyOf(REGISTRY.values());
        }
    }

    private final BlockApiLookup<T, C> lookup;
    private final Map<Block, List<IBlockCapabilityProvider<T, C>>> providers = new IdentityHashMap<>();

    private BlockCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        super(name, typeClass, contextClass);
        this.lookup = BlockApiLookup.get(name, typeClass, contextClass);
    }

    /** {@return the Fabric lookup backing this capability} */
    public BlockApiLookup<T, C> lookup() {
        return lookup;
    }

    void addProvider(Block block, IBlockCapabilityProvider<T, C> provider) {
        providers.computeIfAbsent(block, b -> {
            List<IBlockCapabilityProvider<T, C>> list = new ArrayList<>();
            lookup.registerForBlocks((level, pos, state, blockEntity, context) -> dispatch(list, level, pos, state, blockEntity, context), b);
            return list;
        }).add(provider);
    }

    boolean hasProviders(Block block) {
        return providers.containsKey(block);
    }

    /** {@return the blocks with NeoForge-registered providers} */
    public java.util.Set<Block> registeredBlocks() {
        return java.util.Collections.unmodifiableSet(providers.keySet());
    }

    /** Queries only the NeoForge-registered providers (no Fabric providers or fallbacks). */
    public @Nullable T getFromProviders(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, C context) {
        List<IBlockCapabilityProvider<T, C>> list = providers.get(state.getBlock());
        return list == null ? null : dispatch(list, level, pos, state, blockEntity, context);
    }

    private static <T, C> @Nullable T dispatch(List<IBlockCapabilityProvider<T, C>> list, Level level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, C context) {
        for (IBlockCapabilityProvider<T, C> provider : list) {
            T result = provider.getCapability(level, pos, state, blockEntity, context);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    public @Nullable T getCapability(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context) {
        return lookup.find(level, pos.immutable(), state, blockEntity, context);
    }
}
