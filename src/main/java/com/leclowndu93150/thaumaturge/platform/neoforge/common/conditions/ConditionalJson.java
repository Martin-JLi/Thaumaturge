package com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * Splits loading conditions off a JSON element read by the platform's own loaders. Accepts NeoForge's
 * {@code neoforge:conditions} (+ optional {@code neoforge:value} wrapper) and Fabric's {@code fabric:load_conditions}.
 * Conditions are evaluated later with {@link #test}, once tags are bound.
 */
public record ConditionalJson(JsonElement value, List<ICondition> neoConditions, Optional<ResourceCondition> fabricCondition) {
    private static final String VALUE_KEY = "neoforge:value";

    public static ConditionalJson read(JsonElement element) {
        if (!(element instanceof JsonObject object) || (!object.has(ICondition.CONDITIONS_KEY) && !object.has(ResourceConditions.CONDITIONS_KEY))) {
            return new ConditionalJson(element, List.of(), Optional.empty());
        }
        JsonObject copy = object.deepCopy();
        List<ICondition> neo = new ArrayList<>();
        JsonElement neoJson = copy.remove(ICondition.CONDITIONS_KEY);
        if (neoJson != null) {
            neo.addAll(ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, neoJson).getOrThrow());
        }
        Optional<ResourceCondition> fabric = Optional.empty();
        JsonElement fabricJson = copy.remove(ResourceConditions.CONDITIONS_KEY);
        if (fabricJson != null) {
            fabric = Optional.of(ResourceCondition.CONDITION_CODEC.parse(JsonOps.INSTANCE, fabricJson).getOrThrow());
        }
        JsonElement value = copy.has(VALUE_KEY) ? copy.get(VALUE_KEY) : copy;
        return new ConditionalJson(value, List.copyOf(neo), fabric);
    }

    public boolean hasConditions() {
        return !neoConditions.isEmpty() || fabricCondition.isPresent();
    }

    public boolean test(HolderLookup.Provider registries) {
        return test(neoConditions, fabricCondition, registries);
    }

    public static boolean test(List<ICondition> neo, Optional<ResourceCondition> fabric, HolderLookup.Provider registries) {
        if (!neo.isEmpty() && !ICondition.conditionsMatched(neo, context(registries))) {
            return false;
        }
        return fabric.isEmpty() || fabric.get().test(infoLookup(registries));
    }

    public static ICondition.IContext context(HolderLookup.Provider registries) {
        return new ICondition.IContext() {
            @Override
            public <T> boolean isTagLoaded(TagKey<T> key) {
                return registries.lookup(key.registry()).flatMap(lookup -> lookup.get(key)).map(set -> set.size() > 0).orElse(false);
            }
        };
    }

    public static RegistryOps.RegistryInfoLookup infoLookup(HolderLookup.Provider registries) {
        return new RegistryOps.RegistryInfoLookup() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> Optional<HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryKey) {
                return registries.lookup((ResourceKey<Registry<T>>) (ResourceKey<?>) registryKey).map(l -> (HolderGetter<T>) l);
            }
        };
    }
}
