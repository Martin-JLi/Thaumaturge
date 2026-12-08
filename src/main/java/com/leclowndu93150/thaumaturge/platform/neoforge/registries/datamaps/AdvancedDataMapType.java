package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import com.mojang.serialization.Codec;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** A data map with custom removers and mergers. */
public final class AdvancedDataMapType<R, T, VR extends DataMapValueRemover<R, T>> extends DataMapType<R, T> {
    private final Codec<VR> remover;
    private final DataMapValueMerger<R, T> merger;
    private final @Nullable String noTagsReason;

    private AdvancedDataMapType(ResourceKey<Registry<R>> registryKey, Identifier id, Codec<T> codec, @Nullable Codec<T> networkCodec, boolean mandatorySync, Codec<VR> remover, DataMapValueMerger<R, T> merger, @Nullable String noTagsReason) {
        super(registryKey, id, codec, networkCodec, mandatorySync);
        this.remover = Objects.requireNonNull(remover, "remover must not be null");
        this.merger = Objects.requireNonNull(merger, "merger must not be null");
        this.noTagsReason = noTagsReason;
    }

    public Codec<VR> remover() {
        return remover;
    }

    public DataMapValueMerger<R, T> merger() {
        return merger;
    }

    public boolean supportsTags() {
        return noTagsReason == null;
    }

    public String getNoTagsReason() {
        if (noTagsReason == null) {
            throw new IllegalStateException("DataMapType supports tags");
        }
        return noTagsReason;
    }

    public static <T, R> Builder<T, R, DataMapValueRemover.Default<T, R>> builder(Identifier id, ResourceKey<Registry<R>> registry, Codec<T> codec) {
        return new Builder<T, R, DataMapValueRemover.Default<T, R>>(registry, id, codec).remover(DataMapValueRemover.Default.codec());
    }

    public static final class Builder<T, R, VR extends DataMapValueRemover<R, T>> extends DataMapType.Builder<T, R> {
        private @Nullable Codec<VR> remover;
        private DataMapValueMerger<R, T> merger = DataMapValueMerger.defaultMerger();
        private @Nullable String noTagsReason;

        Builder(ResourceKey<Registry<R>> registryKey, Identifier id, Codec<T> codec) {
            super(registryKey, id, codec);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        public <VR1 extends DataMapValueRemover<R, T>> Builder<T, R, VR1> remover(Codec<VR1> remover) {
            this.remover = (Codec) remover;
            return (Builder<T, R, VR1>) (Builder) this;
        }

        public Builder<T, R, VR> merger(DataMapValueMerger<R, T> merger) {
            this.merger = merger;
            return this;
        }

        @Override
        public Builder<T, R, VR> synced(Codec<T> networkCodec, boolean mandatory) {
            super.synced(networkCodec, mandatory);
            return this;
        }

        public Builder<T, R, VR> disableTagSupport(String reason) {
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("No reason specified");
            }
            this.noTagsReason = reason;
            return this;
        }

        @Override
        public AdvancedDataMapType<R, T, VR> build() {
            return new AdvancedDataMapType<>(registryKey, id, codec, networkCodec, mandatorySync, Objects.requireNonNull(remover), merger, noTagsReason);
        }
    }
}
