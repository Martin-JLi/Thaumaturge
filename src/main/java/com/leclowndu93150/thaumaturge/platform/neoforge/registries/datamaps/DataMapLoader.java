package com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.ConditionalJson;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import org.slf4j.Logger;

/**
 * Loads data maps like NeoForge's DataMapLoader: files {@code data/<ns>/data_maps/<registry folder>/<map path>.json}
 * with {@code replace}, {@code values} (optionally {@code {"value", "replace"}} entries and loading conditions) and
 * {@code remove}. Files are read during the reload; values are decoded and applied once tags are bound
 * ({@link #applyPending}, called from {@code ReloadableServerResourcesMixin}) and then
 * {@link DataMapsUpdatedEvent} ({@code SERVER_RELOAD}) is posted per registry, as NeoForge does.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DataMapLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String PATH = "data_maps";
    public static final Identifier LISTENER_ID = Identifier.fromNamespaceAndPath("thaumaturge", "neoforge/data_maps");

    private static volatile Map<DataMapType<?, ?>, List<JsonObject>> pending = Map.of();

    private DataMapLoader() {}

    public static void init() {
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(LISTENER_ID, new Listener());
    }

    public static String getFolderLocation(Identifier registryId) {
        return (registryId.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? "" : registryId.getNamespace() + "/") + registryId.getPath();
    }

    private static Map<DataMapType<?, ?>, List<JsonObject>> load(ResourceManager manager) {
        Map<DataMapType<?, ?>, List<JsonObject>> result = new LinkedHashMap<>();
        DataMapStore.types().forEach((registryKey, types) -> {
            FileToIdConverter files = FileToIdConverter.json(PATH + "/" + getFolderLocation(registryKey.identifier()));
            for (Map.Entry<Identifier, List<Resource>> entry : files.listMatchingResourceStacks(manager).entrySet()) {
                Identifier typeId = files.fileToId(entry.getKey());
                DataMapType<?, ?> type = types.get(typeId);
                if (type == null) {
                    LOGGER.warn("Found data map file for non-existent data map type '{}' on registry '{}'.", typeId, registryKey.identifier());
                    continue;
                }
                List<JsonObject> stack = new ArrayList<>();
                for (Resource resource : entry.getValue()) {
                    try (Reader reader = resource.openAsReader()) {
                        stack.add(JsonParser.parseReader(reader).getAsJsonObject());
                    } catch (Exception e) {
                        LOGGER.error("Could not read data map of type {} for registry {}", typeId, registryKey.identifier(), e);
                    }
                }
                result.put(type, stack);
            }
        });
        return result;
    }

    /** Builds and installs the loaded data maps against fully loaded registries (tags bound). */
    public static void applyPending(RegistryAccess registries) {
        Map<DataMapType<?, ?>, List<JsonObject>> files = pending;
        Map<ResourceKey<? extends Registry<?>>, Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>>> byRegistry = new LinkedHashMap<>();
        for (Map.Entry<DataMapType<?, ?>, List<JsonObject>> entry : files.entrySet()) {
            DataMapType type = entry.getKey();
            Optional<? extends Registry<?>> registry = registries.lookup(type.registryKey());
            if (registry.isEmpty()) {
                continue;
            }
            byRegistry.computeIfAbsent(type.registryKey(), k -> new IdentityHashMap<>()).put(type, build(registries, (Registry) registry.get(), type, entry.getValue()));
        }
        for (ResourceKey<? extends Registry<?>> key : DataMapStore.types().keySet()) {
            DataMapStore.setAll(key, byRegistry.getOrDefault(key, Map.of()));
        }
        byRegistry.keySet().forEach(key -> NeoForge.EVENT_BUS.post(new DataMapsUpdatedEvent(registries, registries.lookupOrThrow((ResourceKey) key), DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD)));
        FuelAndStrippingBridge.afterDataMapsApplied();
    }

    private record WithSource<R, T>(T value, Either<TagKey<R>, ResourceKey<R>> source) {
    }

    private static <R, T> Map<ResourceKey<?>, T> build(RegistryAccess registries, Registry<R> registry, DataMapType<R, T> type, List<JsonObject> files) {
        RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
        Codec<DataMapEntryValue<T>> entryCodec = entryCodec(type);
        Map<ResourceKey<R>, WithSource<R, T>> result = new HashMap<>();
        DataMapValueMerger<R, T> merger = type instanceof AdvancedDataMapType<R, T, ?> adv ? adv.merger() : DataMapValueMerger.defaultMerger();
        boolean supportsTags = !(type instanceof AdvancedDataMapType<R, T, ?> adv) || adv.supportsTags();
        for (JsonObject file : files) {
            try {
                ConditionalJson fileConditions = ConditionalJson.read(file);
                if (fileConditions.hasConditions() && !fileConditions.test(registries)) {
                    continue;
                }
                if (file.has("replace") && file.get("replace").getAsBoolean()) {
                    result.clear();
                }
                JsonObject values = file.has("values") ? file.getAsJsonObject("values") : new JsonObject();
                for (Map.Entry<String, JsonElement> value : values.entrySet()) {
                    Either<TagKey<R>, ResourceKey<R>> key = parseKey(registry, value.getKey());
                    if (key.left().isPresent() && !supportsTags) {
                        LOGGER.error("Data map {} does not support tags ({}), ignoring {}", type.id(), ((AdvancedDataMapType<?, ?, ?>) type).getNoTagsReason(), value.getKey());
                        continue;
                    }
                    ConditionalJson conditional = ConditionalJson.read(value.getValue());
                    if (conditional.hasConditions() && !conditional.test(registries)) {
                        continue;
                    }
                    DataMapEntryValue<T> decoded = entryCodec.parse(ops, conditional.value()).getOrThrow();
                    resolve(registry, key, true, holder -> {
                        ResourceKey<R> k = holder.unwrapKey().orElseThrow();
                        WithSource<R, T> old = result.get(k);
                        if (old == null || decoded.replace()) {
                            result.put(k, new WithSource<>(decoded.value(), key));
                        } else {
                            result.put(k, new WithSource<>(merger.merge(registry, old.source(), old.value(), key, decoded.value()), key));
                        }
                    });
                }
                if (file.has("remove")) {
                    applyRemovals(registry, type, ops, file.get("remove"), result);
                }
            } catch (Exception e) {
                LOGGER.error("Could not apply data map file of type {} for registry {}", type.id(), registry.key().identifier(), e);
            }
        }
        Map<ResourceKey<?>, T> out = new HashMap<>();
        result.forEach((k, v) -> out.put(k, v.value()));
        return out;
    }

    private static <R, T> void applyRemovals(Registry<R> registry, DataMapType<R, T> type, RegistryOps<JsonElement> ops, JsonElement remove, Map<ResourceKey<R>, WithSource<R, T>> result) {
        Codec<DataMapValueRemover<R, T>> removerCodec = type instanceof AdvancedDataMapType<R, T, ?> adv ? (Codec) adv.remover() : null;
        List<Map.Entry<String, Optional<JsonElement>>> entries = new ArrayList<>();
        if (remove instanceof JsonArray array) {
            for (JsonElement element : array) {
                if (element.isJsonPrimitive()) {
                    entries.add(Map.entry(element.getAsString(), Optional.empty()));
                } else {
                    JsonObject object = element.getAsJsonObject();
                    entries.add(Map.entry(object.get("key").getAsString(), Optional.ofNullable(object.get("remover"))));
                }
            }
        } else if (remove instanceof JsonObject object) {
            object.entrySet().forEach(e -> entries.add(Map.entry(e.getKey(), Optional.of(e.getValue()))));
        }
        for (Map.Entry<String, Optional<JsonElement>> entry : entries) {
            Either<TagKey<R>, ResourceKey<R>> key = parseKey(registry, entry.getKey());
            Optional<DataMapValueRemover<R, T>> remover = entry.getValue().filter(json -> removerCodec != null).map(json -> removerCodec.parse(ops, json).getOrThrow());
            resolve(registry, key, false, holder -> {
                ResourceKey<R> k = holder.unwrapKey().orElseThrow();
                if (remover.isEmpty()) {
                    result.remove(k);
                    return;
                }
                WithSource<R, T> old = result.get(k);
                if (old != null) {
                    Optional<T> newValue = remover.get().remove(old.value(), registry, old.source(), holder.value());
                    if (newValue.isEmpty()) {
                        result.remove(k);
                    } else {
                        result.put(k, new WithSource<>(newValue.get(), old.source()));
                    }
                }
            });
        }
    }

    private static <R> Either<TagKey<R>, ResourceKey<R>> parseKey(Registry<R> registry, String text) {
        return text.startsWith("#") ? Either.left(TagKey.create(registry.key(), Identifier.parse(text.substring(1)))) : Either.right(ResourceKey.create(registry.key(), Identifier.parse(text)));
    }

    private static <R> void resolve(Registry<R> registry, Either<TagKey<R>, ResourceKey<R>> key, boolean required, Consumer<Holder<R>> consumer) {
        if (key.left().isPresent()) {
            registry.getTagOrEmpty(key.left().get()).forEach(consumer);
        } else {
            Optional<Holder.Reference<R>> holder = registry.get(key.right().orElseThrow());
            if (holder.isPresent()) {
                consumer.accept(holder.get());
            } else if (required) {
                LOGGER.error("Object with ID {} specified in data map for registry {} doesn't exist", key.right().get().identifier(), registry.key().identifier());
            }
        }
    }

    record DataMapEntryValue<T>(T value, boolean replace) {
    }

    private static <T> Codec<DataMapEntryValue<T>> entryCodec(DataMapType<?, T> type) {
        Codec<DataMapEntryValue<T>> wrapped = RecordCodecBuilder
                .create(i -> i.group(type.codec().fieldOf("value").forGetter(DataMapEntryValue::value), Codec.BOOL.optionalFieldOf("replace", false).forGetter(DataMapEntryValue::replace)).apply(i,
                        DataMapEntryValue::new));
        return Codec.either(wrapped, type.codec()).xmap(e -> e.map(Function.identity(), v -> new DataMapEntryValue<>(v, false)), Either::left);
    }

    private static final class Listener implements PreparableReloadListener {
        @Override
        public CompletableFuture<Void> reload(SharedState sharedState, Executor backgroundExecutor, PreparationBarrier barrier, Executor gameExecutor) {
            return CompletableFuture.supplyAsync(() -> load(sharedState.resourceManager()), backgroundExecutor).thenCompose(barrier::wait).thenAcceptAsync(loaded -> pending = loaded, gameExecutor);
        }
    }
}
