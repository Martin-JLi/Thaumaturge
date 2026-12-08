package com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

/**
 * NeoForge loading condition. On Fabric, recipes and other vanilla-loaded files use Fabric resource conditions, so
 * every condition converts with {@link #toFabric()} (datagen should write {@code fabric:load_conditions}). Files read by
 * the platform itself (data maps, loot modifiers) also accept NeoForge's {@code neoforge:conditions} via {@link #CODEC}.
 */
public interface ICondition {
    String CONDITIONS_KEY = "neoforge:conditions";
    Codec<ICondition> CODEC = Identifier.CODEC.<ICondition>partialDispatch("type", condition -> com.mojang.serialization.DataResult.success(Conditions.typeOf(condition)), Conditions::codecOf);
    Codec<List<ICondition>> LIST_CODEC = CODEC.listOf();

    boolean test(IContext context);

    MapCodec<? extends ICondition> codec();

    /** The equivalent Fabric resource condition. */
    ResourceCondition toFabric();

    static boolean conditionsMatched(List<ICondition> conditions, IContext context) {
        for (ICondition condition : conditions) {
            if (!condition.test(context)) {
                return false;
            }
        }
        return true;
    }

    /** Registers an additional condition type for {@link #CODEC}. */
    static void register(Identifier id, MapCodec<? extends ICondition> codec) {
        Conditions.register(id, codec);
    }

    static Map<Identifier, MapCodec<? extends ICondition>> types() {
        return Conditions.types();
    }

    interface IContext {
        IContext EMPTY = new IContext() {
            @Override
            public <T> boolean isTagLoaded(TagKey<T> key) {
                return false;
            }
        };

        /** Whether the tag exists and is non-empty. */
        <T> boolean isTagLoaded(TagKey<T> key);
    }
}
