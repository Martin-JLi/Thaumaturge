package com.leclowndu93150.thaumaturge.platform.mixin.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.fabric.DefaultResourceCache;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Item.class)
public abstract class ItemDefaultResourceMixin implements DefaultResourceCache {
    @Unique
    private volatile @Nullable Object thaumaturge$defaultResource;

    @Override
    public @Nullable Object thaumaturge$getDefaultResource() {
        return thaumaturge$defaultResource;
    }

    @Override
    public void thaumaturge$setDefaultResource(Object resource) {
        thaumaturge$defaultResource = resource;
    }
}
