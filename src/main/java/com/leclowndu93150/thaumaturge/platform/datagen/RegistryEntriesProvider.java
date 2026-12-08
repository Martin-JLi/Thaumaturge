package com.leclowndu93150.thaumaturge.platform.datagen;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryValidator;
import net.minecraft.resources.ResourceKey;

/**
 * Writes the datapack registry entries (world, dimension and reloadable layers, plus any extra registries such as
 * NeoForge's biome modifiers) whose ids belong to {@code namespace}, like NeoForge's
 * {@code DatapackBuiltinEntriesProvider}. Entries come from the lookup built from
 * {@code DataGeneratorEntrypoint#buildRegistry}/{@code #buildReloadableRegistry}; files go to the usual
 * {@code data/<ns>/<registry dir>/<path>.json} location ({@code <registry dir>} is namespaced for modded registries).
 */
public final class RegistryEntriesProvider implements DataProvider {
    private final PackOutput output;
    private final CompletableFuture<HolderLookup.Provider> registries;
    private final String namespace;
    private final Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.RegistryData<?>> registryData = new LinkedHashMap<>();

    public RegistryEntriesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String namespace, Collection<RegistryDataLoader.RegistryData<?>> extraRegistries) {
        this.output = output;
        this.registries = registries;
        this.namespace = namespace;
        for (RegistryDataLoader.RegistryData<?> data : DynamicRegistries.getAllDynamicRegistries()) {
            this.registryData.putIfAbsent(data.key(), data);
        }
        for (RegistryDataLoader.RegistryData<?> data : extraRegistries) {
            this.registryData.putIfAbsent(data.key(), data);
        }
    }

    public static <T> RegistryDataLoader.RegistryData<T> registry(ResourceKey<? extends Registry<T>> key, Codec<T> codec) {
        return new RegistryDataLoader.RegistryData<>(key, codec, RegistryValidator.none());
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.registries.thenCompose(lookup -> {
            DynamicOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
            List<CompletableFuture<?>> futures = new ArrayList<>();
            for (RegistryDataLoader.RegistryData<?> data : this.registryData.values()) {
                dump(cache, lookup, ops, data, futures);
            }
            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
        });
    }

    private <T> void dump(CachedOutput cache, HolderLookup.Provider lookup, DynamicOps<JsonElement> ops, RegistryDataLoader.RegistryData<T> data, List<CompletableFuture<?>> futures) {
        lookup.lookup(data.key()).ifPresent(registry -> {
            PackOutput.PathProvider pathProvider = this.output.createRegistryElementsPathProvider(data.key());
            registry.listElements().filter(holder -> holder.key().identifier().getNamespace().equals(this.namespace)).forEach(holder -> {
                Path path = pathProvider.json(holder.key().identifier());
                futures.add(data.elementCodec().encodeStart(ops, holder.value()).mapOrElse(json -> DataProvider.saveStable(cache, json, path),
                        error -> CompletableFuture.failedFuture(new IllegalStateException("Couldn't generate file '" + path + "': " + error.message()))));
            });
        });
    }

    @Override
    public String getName() {
        return "Datapack registry entries for " + this.namespace;
    }
}
