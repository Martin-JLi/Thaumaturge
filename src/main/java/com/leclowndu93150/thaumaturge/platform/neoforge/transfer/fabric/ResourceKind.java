package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric;

import com.google.common.primitives.Ints;
import com.leclowndu93150.thaumaturge.platform.neoforge.fluids.FluidType;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fluid.FluidResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.item.ItemResource;
import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.Resource;
import java.util.function.Function;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant;

/**
 * Conversion between a NeoForge resource type and a Fabric variant type, including the amount unit. Fluid amounts are
 * millibuckets (1000 per bucket) on NeoForge and droplets (81000 per bucket) on Fabric.
 */
public final class ResourceKind<T extends Resource, V extends TransferVariant<?>> {
    public static final ResourceKind<ItemResource, ItemVariant> ITEM = new ResourceKind<>("item", ItemResource::toVariant, ItemResource::of, 1);
    public static final ResourceKind<FluidResource, FluidVariant> FLUID = new ResourceKind<>("fluid", FluidResource::toVariant, FluidResource::of, FluidConstants.BUCKET / FluidType.BUCKET_VOLUME);

    private final String name;
    private final Function<T, V> toVariant;
    private final Function<V, T> fromVariant;
    private final long scale;

    private ResourceKind(String name, Function<T, V> toVariant, Function<V, T> fromVariant, long scale) {
        this.name = name;
        this.toVariant = toVariant;
        this.fromVariant = fromVariant;
        this.scale = scale;
    }

    public V toVariant(T resource) {
        return toVariant.apply(resource);
    }

    public T fromVariant(V variant) {
        return fromVariant.apply(variant);
    }

    /** {@return how many Fabric units make up one NeoForge unit} */
    public long scale() {
        return scale;
    }

    public long toFabricAmount(long neoAmount) {
        return neoAmount * scale;
    }

    /** Converts a Fabric amount to NeoForge units, rounding down. */
    public long toNeoAmount(long fabricAmount) {
        return fabricAmount / scale;
    }

    public int toNeoAmountInt(long fabricAmount) {
        return Ints.saturatedCast(fabricAmount / scale);
    }

    @Override
    public String toString() {
        return name;
    }
}
