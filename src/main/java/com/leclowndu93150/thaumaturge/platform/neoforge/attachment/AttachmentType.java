package com.leclowndu93150.thaumaturge.platform.neoforge.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge-style attachment type backed by a Fabric data attachment. The Fabric type is created when the holder is
 * registered through the NeoForge attachment registry key (see RegistrationHooks).
 */
public final class AttachmentType<T> {
    private final Function<IAttachmentHolder, T> defaultValue;
    private final @Nullable Codec<T> codec;
    private final boolean copyOnDeath;
    private final @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    private final @Nullable BiPredicate<IAttachmentHolder, ServerPlayer> sendToPlayer;
    private net.fabricmc.fabric.api.attachment.v1.@Nullable AttachmentType<T> fabric;

    private AttachmentType(Builder<T> builder) {
        this.defaultValue = builder.defaultValue;
        this.codec = builder.codec;
        this.copyOnDeath = builder.copyOnDeath;
        this.streamCodec = builder.streamCodec;
        this.sendToPlayer = builder.sendToPlayer;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValueSupplier) {
        return new Builder<>(holder -> defaultValueSupplier.get());
    }

    public static <T> Builder<T> builder(Function<IAttachmentHolder, T> defaultValueConstructor) {
        return new Builder<>(defaultValueConstructor);
    }

    public T createDefault(IAttachmentHolder holder) {
        return defaultValue.apply(holder);
    }

    public net.fabricmc.fabric.api.attachment.v1.AttachmentType<T> fabric() {
        return Objects.requireNonNull(fabric, "Attachment type used before registration");
    }

    /** Called once when the attachment is registered. */
    public void bind(Identifier id) {
        if (fabric != null) {
            return;
        }
        fabric = AttachmentRegistry.<T>create(id, b -> {
            if (codec != null) {
                b.persistent(codec);
            }
            if (copyOnDeath) {
                b.copyOnDeath();
            }
            if (streamCodec != null) {
                BiPredicate<IAttachmentHolder, ServerPlayer> predicate = sendToPlayer;
                AttachmentSyncPredicate sync = predicate == null ? AttachmentSyncPredicate.all() : (target, player) -> predicate.test((IAttachmentHolder) target, player);
                b.syncWith(streamCodec, sync);
            }
        });
    }

    public static final class Builder<T> {
        private final Function<IAttachmentHolder, T> defaultValue;
        private @Nullable Codec<T> codec;
        private boolean copyOnDeath;
        private @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
        private @Nullable BiPredicate<IAttachmentHolder, ServerPlayer> sendToPlayer;

        private Builder(Function<IAttachmentHolder, T> defaultValue) {
            this.defaultValue = defaultValue;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        /** Fabric attachments cannot skip serialization per value; the predicate is accepted for API compatibility. */
        public Builder<T> serialize(Codec<T> codec, Predicate<? super T> shouldSerialize) {
            return serialize(codec);
        }

        public Builder<T> serialize(MapCodec<T> codec) {
            return serialize(codec.codec());
        }

        public Builder<T> serialize(MapCodec<T> codec, Predicate<? super T> shouldSerialize) {
            return serialize(codec.codec());
        }

        public Builder<T> copyOnDeath() {
            this.copyOnDeath = true;
            return this;
        }

        public Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }

        public Builder<T> sync(BiPredicate<IAttachmentHolder, ServerPlayer> sendToPlayer, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.sendToPlayer = sendToPlayer;
            this.streamCodec = streamCodec;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this);
        }
    }
}
