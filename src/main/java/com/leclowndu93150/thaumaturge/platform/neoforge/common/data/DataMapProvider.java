package com.leclowndu93150.thaumaturge.platform.neoforge.common.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.platform.datagen.FabricConditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.ICondition;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.DataMapType;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * Mirror of NeoForge's {@code DataMapProvider}. Writes NeoForge-format data map files to
 * {@code data/<ns>/data_maps/<registry>/<name>.json}:
 * <pre>{ "replace": bool?, "values": { "id" | "#tag": value | {"value": v, "replace": bool?, "fabric:load_conditions": [...]?} }, "remove": [...]?, "fabric:load_conditions": [...]? }</pre>
 * Load conditions are written as Fabric resource conditions ({@code fabric:load_conditions}); a conditional entry
 * always uses the explicit {@code {"value": ...}} object form.
 */
public abstract class DataMapProvider implements DataProvider {
    public static final String PATH = "data_maps";

    protected final CompletableFuture<HolderLookup.Provider> lookupProvider;
    protected final PackOutput.PathProvider pathProvider;
    private final Map<DataMapType<?, ?>, Builder<?, ?>> builders = new LinkedHashMap<>();

    protected DataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this.lookupProvider = lookupProvider;
        this.pathProvider = packOutput.createPathProvider(PackOutput.Target.DATA_PACK, PATH);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return lookupProvider.thenCompose(provider -> {
            this.builders.clear();
            gather(provider);

            final DynamicOps<JsonElement> ops = provider.createSerializationContext(JsonOps.INSTANCE);

            return CompletableFuture.allOf(this.builders.entrySet().stream().map(entry -> {
                DataMapType<?, ?> type = entry.getKey();
                final Path path = this.pathProvider.json(type.id().withPrefix(getFolderLocation(type.registryKey().identifier()) + "/"));
                JsonElement json;
                try {
                    json = entry.getValue().encode(ops);
                } catch (RuntimeException e) {
                    throw new RuntimeException("Failed to encode " + path + ": " + e.getMessage(), e);
                }
                return DataProvider.saveStable(cache, json, path);
            }).toArray(CompletableFuture[]::new));
        });
    }

    /** Same folder layout as NeoForge's {@code DataMapLoader#getFolderLocation}. */
    public static String getFolderLocation(Identifier registryId) {
        return (registryId.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? "" : registryId.getNamespace() + "/") + registryId.getPath();
    }

    /**
     * Generate data map entries.
     */
    protected abstract void gather(HolderLookup.Provider provider);

    @SuppressWarnings("unchecked")
    public <T, R> Builder<T, R> builder(DataMapType<R, T> type) {
        return (Builder<T, R>) builders.computeIfAbsent(type, k -> new Builder<>(type));
    }

    @Override
    public String getName() {
        return "Data Maps";
    }

    private record Entry<T>(T value, boolean replace, List<ICondition> conditions) {
    }

    public static class Builder<T, R> {
        private final Map<Either<TagKey<R>, ResourceKey<R>>, Entry<T>> values = new LinkedHashMap<>();
        protected final List<Either<TagKey<R>, ResourceKey<R>>> removals = new ArrayList<>();
        protected final ResourceKey<Registry<R>> registryKey;
        private final DataMapType<R, T> type;
        private final List<ICondition> conditions = new ArrayList<>();

        private boolean replace;

        public Builder(DataMapType<R, T> type) {
            this.type = type;
            this.registryKey = type.registryKey();
        }

        public Builder<T, R> add(ResourceKey<R> key, T value, boolean replace, ICondition... conditions) {
            this.values.put(Either.right(key), new Entry<>(value, replace, List.of(conditions)));
            return this;
        }

        public Builder<T, R> add(Identifier id, T value, boolean replace, ICondition... conditions) {
            return add(ResourceKey.create(registryKey, id), value, replace, conditions);
        }

        public Builder<T, R> add(Holder<R> object, T value, boolean replace, ICondition... conditions) {
            return add(object.unwrapKey().orElseThrow(), value, replace, conditions);
        }

        public Builder<T, R> add(TagKey<R> tag, T value, boolean replace, ICondition... conditions) {
            this.values.put(Either.left(tag), new Entry<>(value, replace, List.of(conditions)));
            return this;
        }

        public Builder<T, R> remove(Identifier id) {
            this.removals.add(Either.right(ResourceKey.create(registryKey, id)));
            return this;
        }

        public Builder<T, R> remove(TagKey<R> tag) {
            this.removals.add(Either.left(tag));
            return this;
        }

        public Builder<T, R> remove(Holder<R> value) {
            this.removals.add(Either.right(value.unwrapKey().orElseThrow()));
            return this;
        }

        public Builder<T, R> replace(boolean replace) {
            this.replace = replace;
            return this;
        }

        public Builder<T, R> conditions(ICondition... conditions) {
            Collections.addAll(this.conditions, conditions);
            return this;
        }

        JsonElement encode(DynamicOps<JsonElement> ops) {
            JsonObject root = new JsonObject();
            FabricConditions.addTo(root, this.conditions);
            if (this.replace) {
                root.addProperty("replace", true);
            }
            JsonObject values = new JsonObject();
            this.values.forEach((key, entry) -> values.add(keyString(key), encodeEntry(ops, entry)));
            root.add("values", values);
            if (!this.removals.isEmpty()) {
                JsonArray remove = new JsonArray();
                this.removals.forEach(key -> remove.add(keyString(key)));
                root.add("remove", remove);
            }
            return root;
        }

        private JsonElement encodeEntry(DynamicOps<JsonElement> ops, Entry<T> entry) {
            JsonElement value = this.type.codec().encodeStart(ops, entry.value()).getOrThrow(msg -> new IllegalStateException("Failed to encode value of " + this.type.id() + ": " + msg));
            if (!entry.replace() && entry.conditions().isEmpty()) {
                return value;
            }
            JsonObject object = new JsonObject();
            FabricConditions.addTo(object, entry.conditions());
            object.add("value", value);
            if (entry.replace()) {
                object.addProperty("replace", true);
            }
            return object;
        }

        private static <R> String keyString(Either<TagKey<R>, ResourceKey<R>> key) {
            return key.map(tag -> "#" + tag.location(), element -> element.identifier().toString());
        }
    }
}
