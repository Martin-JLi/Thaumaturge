package com.leclowndu93150.thaumaturge.platform.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.ICondition;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.NotCondition;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.TagEmptyCondition;
import com.mojang.serialization.JsonOps;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.tags.TagKey;

/**
 * Translates the NeoForge load conditions used by Thaumaturge's datagen into Fabric resource conditions, which are
 * written under {@code fabric:load_conditions} instead of {@code neoforge:conditions}.
 */
public final class FabricConditions {
    private FabricConditions() {}

    public static ResourceCondition toFabric(ICondition condition) {
        if (condition instanceof NotCondition not) {
            // !tagEmpty(tag) is exactly Fabric's tags_populated
            if (not.value() instanceof TagEmptyCondition<?> empty) {
                return tagsPopulated(empty.tag());
            }
            return ResourceConditions.not(toFabric(not.value()));
        }
        if (condition instanceof TagEmptyCondition<?> empty) {
            return ResourceConditions.not(tagsPopulated(empty.tag()));
        }
        throw new IllegalArgumentException("No Fabric equivalent for NeoForge condition " + condition);
    }

    public static List<ResourceCondition> toFabricList(Collection<? extends ICondition> conditions) {
        return conditions.stream().map(FabricConditions::toFabric).toList();
    }

    /** Encodes {@code conditions} as the value of the {@code fabric:load_conditions} key. */
    public static JsonElement encode(List<ResourceCondition> conditions) {
        return ResourceCondition.LIST_CODEC.encodeStart(JsonOps.INSTANCE, conditions).getOrThrow();
    }

    /** Adds the {@code fabric:load_conditions} entry to {@code object} if there are any conditions. */
    public static void addTo(JsonObject object, Collection<? extends ICondition> conditions) {
        if (!conditions.isEmpty()) {
            object.add(ResourceConditions.CONDITIONS_KEY, encode(toFabricList(conditions)));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> ResourceCondition tagsPopulated(TagKey<T> tag) {
        return ResourceConditions.tagsPopulated(tag.registry(), tag);
    }
}
