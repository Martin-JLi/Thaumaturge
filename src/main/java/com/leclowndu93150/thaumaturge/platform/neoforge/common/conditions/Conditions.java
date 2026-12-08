package com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

/** NeoForge's built-in condition types, keyed by their NeoForge ids (used for decoding only). */
final class Conditions {
    private static final Map<Identifier, MapCodec<? extends ICondition>> TYPES = new ConcurrentHashMap<>();

    static {
        register(id("true"), TrueCondition.CODEC);
        register(id("false"), FalseCondition.CODEC);
        register(id("not"), NotCondition.CODEC);
        register(id("and"), AndCondition.CODEC);
        register(id("or"), OrCondition.CODEC);
        register(id("mod_loaded"), ModLoadedCondition.CODEC);
        register(id("tag_empty"), TagEmptyCondition.CODEC);
    }

    private Conditions() {}

    static void register(Identifier id, MapCodec<? extends ICondition> codec) {
        TYPES.put(id, codec);
    }

    static Map<Identifier, MapCodec<? extends ICondition>> types() {
        return Map.copyOf(TYPES);
    }

    static Identifier typeOf(ICondition condition) {
        for (Map.Entry<Identifier, MapCodec<? extends ICondition>> entry : TYPES.entrySet()) {
            if (entry.getValue() == condition.codec()) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Unregistered condition codec " + condition.codec());
    }

    static DataResult<MapCodec<? extends ICondition>> codecOf(Identifier id) {
        MapCodec<? extends ICondition> codec = TYPES.get(id);
        return codec == null ? DataResult.error(() -> "Unknown condition type " + id) : DataResult.success(codec);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("neoforge", path);
    }

    record TrueCondition() implements ICondition {
        static final MapCodec<TrueCondition> CODEC = MapCodec.unit(new TrueCondition());

        @Override
        public boolean test(IContext context) {
            return true;
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }

        @Override
        public ResourceCondition toFabric() {
            return ResourceConditions.alwaysTrue();
        }
    }

    record FalseCondition() implements ICondition {
        static final MapCodec<FalseCondition> CODEC = MapCodec.unit(new FalseCondition());

        @Override
        public boolean test(IContext context) {
            return false;
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }

        @Override
        public ResourceCondition toFabric() {
            return ResourceConditions.alwaysFalse();
        }
    }

    record AndCondition(List<ICondition> children) implements ICondition {
        static final MapCodec<AndCondition> CODEC = RecordCodecBuilder
                .mapCodec(i -> i.group(Codec.lazyInitialized(() -> ICondition.LIST_CODEC).fieldOf("values").forGetter(AndCondition::children)).apply(i, AndCondition::new));

        @Override
        public boolean test(IContext context) {
            return ICondition.conditionsMatched(children, context);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }

        @Override
        public ResourceCondition toFabric() {
            return ResourceConditions.and(children.stream().map(ICondition::toFabric).toArray(ResourceCondition[]::new));
        }
    }

    record OrCondition(List<ICondition> children) implements ICondition {
        static final MapCodec<OrCondition> CODEC = RecordCodecBuilder
                .mapCodec(i -> i.group(Codec.lazyInitialized(() -> ICondition.LIST_CODEC).fieldOf("values").forGetter(OrCondition::children)).apply(i, OrCondition::new));

        @Override
        public boolean test(IContext context) {
            return children.stream().anyMatch(child -> child.test(context));
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }

        @Override
        public ResourceCondition toFabric() {
            return ResourceConditions.or(children.stream().map(ICondition::toFabric).toArray(ResourceCondition[]::new));
        }
    }

    record ModLoadedCondition(String modid) implements ICondition {
        static final MapCodec<ModLoadedCondition> CODEC = RecordCodecBuilder
                .mapCodec(i -> i.group(Codec.STRING.fieldOf("modid").forGetter(ModLoadedCondition::modid)).apply(i, ModLoadedCondition::new));

        @Override
        public boolean test(IContext context) {
            return FabricLoader.getInstance().isModLoaded(modid);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }

        @Override
        public ResourceCondition toFabric() {
            return ResourceConditions.allModsLoaded(modid);
        }
    }
}
