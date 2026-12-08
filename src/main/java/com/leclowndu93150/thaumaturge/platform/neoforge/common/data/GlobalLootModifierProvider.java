package com.leclowndu93150.thaumaturge.platform.neoforge.common.data;

import com.google.gson.JsonElement;
import com.leclowndu93150.thaumaturge.platform.datagen.FabricConditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.ICondition;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.loot.IGlobalLootModifier;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/**
 * Mirror of NeoForge 26.3's {@code GlobalLootModifierProvider}: writes one file per modifier to
 * {@code data/<modid>/loot_modifiers/<name>.json}. Load conditions are written as {@code fabric:load_conditions}.
 */
public abstract class GlobalLootModifierProvider implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registriesLookup;
    protected HolderLookup.Provider registries;
    private final String modid;
    private final Map<String, Modifier> toSerialize = new LinkedHashMap<>();

    public GlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String modid) {
        this.output = output;
        this.registriesLookup = registries;
        this.modid = modid;
    }

    /**
     * Call {@link #add} here, which will pass in the necessary information to write the jsons.
     */
    protected abstract void start();

    @Override
    public final CompletableFuture<?> run(CachedOutput cache) {
        return this.registriesLookup.thenCompose(registries -> this.run(cache, registries));
    }

    protected CompletableFuture<?> run(CachedOutput cache, HolderLookup.Provider registries) {
        this.registries = registries;
        this.toSerialize.clear();
        start();

        Path modifierFolderPath = this.output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(this.modid).resolve("loot_modifiers");
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        List<CompletableFuture<?>> futures = new ArrayList<>();

        for (var entry : toSerialize.entrySet()) {
            Path modifierPath = modifierFolderPath.resolve(entry.getKey() + ".json");
            JsonElement json = IGlobalLootModifier.DIRECT_CODEC.encodeStart(ops, entry.getValue().modifier())
                    .getOrThrow(msg -> new IllegalStateException("Failed to encode " + modifierPath + ": " + msg));
            FabricConditions.addTo(json.getAsJsonObject(), entry.getValue().conditions());
            futures.add(DataProvider.saveStable(cache, json, modifierPath));
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    public <T extends IGlobalLootModifier> void add(String modifier, T instance, List<ICondition> conditions) {
        this.toSerialize.put(modifier, new Modifier(instance, List.copyOf(conditions)));
    }

    public <T extends IGlobalLootModifier> void add(String modifier, T instance, ICondition... conditions) {
        add(modifier, instance, Arrays.asList(conditions));
    }

    @Override
    public String getName() {
        return "Global Loot Modifiers : " + modid;
    }

    private record Modifier(IGlobalLootModifier modifier, List<ICondition> conditions) {
    }
}
