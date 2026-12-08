package com.leclowndu93150.thaumaturge.platform.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import java.util.Objects;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge ingredient type. Registering it (through the {@code ingredient_serializer} DeferredRegister) binds it to a
 * Fabric {@link CustomIngredientSerializer} with the same id, so recipes use {@code "fabric:type": "<id>"}.
 */
public final class IngredientType<T extends ICustomIngredient> {
    private final MapCodec<T> codec;
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    private @Nullable CustomIngredientSerializer<T> serializer;

    public IngredientType(MapCodec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        this.codec = codec;
        this.streamCodec = streamCodec;
    }

    public IngredientType(MapCodec<T> codec) {
        this(codec, ByteBufCodecs.fromCodecWithRegistries(codec.codec()));
    }

    public MapCodec<T> codec() {
        return codec;
    }

    public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }

    public CustomIngredientSerializer<T> serializer() {
        return Objects.requireNonNull(serializer, "Ingredient type used before it was registered");
    }

    @SuppressWarnings("unchecked")
    public synchronized void bind(Identifier id) {
        if (serializer != null) {
            return;
        }
        StreamCodec<RegistryFriendlyByteBuf, T> stream = (StreamCodec<RegistryFriendlyByteBuf, T>) streamCodec;
        serializer = new CustomIngredientSerializer<>() {
            @Override
            public Identifier getIdentifier() {
                return id;
            }

            @Override
            public MapCodec<T> getCodec() {
                return codec;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, T> getStreamCodec() {
                return stream;
            }
        };
        CustomIngredientSerializer.register(serializer);
    }
}
