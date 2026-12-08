package com.leclowndu93150.thaumaturge.platform.neoforge.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

/**
 * A data-driven modifier applied to the final drops of every loot table, loaded from
 * {@code data/<ns>/loot_modifiers/*.json} by {@link LootModifierManager}.
 */
public interface IGlobalLootModifier {
    /** Modifier serializers by type id (NeoForge's {@code global_loot_modifier_serializers}). */
    Map<Identifier, MapCodec<? extends IGlobalLootModifier>> SERIALIZERS = new ConcurrentHashMap<>();

    Codec<IGlobalLootModifier> DIRECT_CODEC = Identifier.CODEC.<IGlobalLootModifier>partialDispatch("type", modifier -> DataResult.success(typeOf(modifier)), id -> {
        MapCodec<? extends IGlobalLootModifier> codec = SERIALIZERS.get(id);
        return codec == null ? DataResult.<MapCodec<? extends IGlobalLootModifier>>error(() -> "Unknown loot modifier type " + id) : DataResult.<MapCodec<? extends IGlobalLootModifier>>success(codec);
    });

    int DEFAULT_PRIORITY = 1000;

    ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context);

    MapCodec<? extends IGlobalLootModifier> codec();

    default int priority() {
        return DEFAULT_PRIORITY;
    }

    static void registerSerializer(Identifier id, MapCodec<? extends IGlobalLootModifier> codec) {
        SERIALIZERS.put(id, codec);
    }

    static Identifier typeOf(IGlobalLootModifier modifier) {
        MapCodec<? extends IGlobalLootModifier> codec = modifier.codec();
        for (Map.Entry<Identifier, MapCodec<? extends IGlobalLootModifier>> entry : SERIALIZERS.entrySet()) {
            if (entry.getValue() == codec) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Unregistered loot modifier codec " + codec);
    }
}
