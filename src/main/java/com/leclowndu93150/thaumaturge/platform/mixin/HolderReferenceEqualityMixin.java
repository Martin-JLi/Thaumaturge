package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * NeoForge patches Holder.Reference to compare by key so DeferredHolders and registry holders are interchangeable
 * (e.g. as map keys). Reproduced here.
 */
@Mixin(Holder.Reference.class)
public abstract class HolderReferenceEqualityMixin<T> {
    @Shadow
    private @Nullable ResourceKey<T> key;

    @Override
    public int hashCode() {
        return key == null ? System.identityHashCode(this) : key.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof Holder.Reference<?> other && key != null) {
            return key.equals(other.keyOrNull());
        }
        return false;
    }

    /** NeoForge: the key if bound, else null (never throws for unbound intrusive holders). */
    public @Nullable ResourceKey<T> keyOrNull() {
        return key;
    }
}
