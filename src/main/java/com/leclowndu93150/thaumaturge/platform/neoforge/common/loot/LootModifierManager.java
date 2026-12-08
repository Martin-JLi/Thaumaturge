package com.leclowndu93150.thaumaturge.platform.neoforge.common.loot;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.conditions.ConditionalJson;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Loads global loot modifiers from {@code data/<ns>/loot_modifiers/*.json} (NeoForge 26.3 layout; NeoForge's
 * {@code neoforge:conditions} and Fabric's {@code fabric:load_conditions} are honoured) and applies them, highest
 * priority first, to the final drops of {@code LootTable#getRandomItems} (see {@code LootTableMixin}).
 */
public final class LootModifierManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Identifier LISTENER_ID = Identifier.fromNamespaceAndPath("thaumaturge", "neoforge/loot_modifiers");
    private static final FileToIdConverter FILES = FileToIdConverter.json("loot_modifiers");
    private static final ThreadLocal<Identifier> QUERIED = ThreadLocal.withInitial(() -> LootTableIdCondition.UNKNOWN_LOOT_TABLE);

    private static volatile List<Pending> pending = List.of();
    private static volatile List<Entry> sorted = List.of();
    private static volatile @Nullable Map<LootTable, Identifier> tableIds;

    private LootModifierManager() {}

    public static void init() {
        IGlobalLootModifier.registerSerializer(Identifier.fromNamespaceAndPath("neoforge", "add_table"), AddTableLootModifier.CODEC);
        ResourceLoader.get(net.minecraft.server.packs.PackType.SERVER_DATA).registerReloadListener(LISTENER_ID, new Listener());
    }

    /** The id of the loot table whose drops are currently being modified, as NeoForge's queried loot table id. */
    public static Identifier queriedLootTableId() {
        return QUERIED.get();
    }

    public static List<IGlobalLootModifier> getSortedModifiers() {
        return sorted.stream().map(Entry::modifier).toList();
    }

    /** Evaluates conditions of the freshly loaded modifiers once tags are bound, and activates them. */
    public static void applyPending(HolderLookup.Provider registries) {
        List<Entry> active = new ArrayList<>();
        for (Pending p : pending) {
            if (p.json().test(registries)) {
                try {
                    RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
                    active.add(new Entry(p.id(), IGlobalLootModifier.DIRECT_CODEC.parse(ops, p.json().value()).getOrThrow()));
                } catch (Exception e) {
                    LOGGER.error("Couldn't parse loot modifier {}", p.id(), e);
                }
            }
        }
        active.sort(Comparator.comparingInt(e -> -e.modifier().priority()));
        sorted = List.copyOf(active);
        tableIds = null;
    }

    public static ObjectArrayList<ItemStack> modifyLoot(LootTable table, ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        List<Entry> modifiers = sorted;
        if (modifiers.isEmpty()) {
            return generatedLoot;
        }
        Identifier previous = QUERIED.get();
        Identifier id = tableId(table, context);
        QUERIED.set(id);
        try {
            for (Entry entry : modifiers) {
                try {
                    generatedLoot = entry.modifier().apply(generatedLoot, context);
                } catch (Exception e) {
                    LOGGER.error("Error applying global loot modifier {} for loot table {}!", entry.id(), id, e);
                }
            }
        } finally {
            QUERIED.set(previous);
        }
        return generatedLoot;
    }

    private static Identifier tableId(LootTable table, LootContext context) {
        Map<LootTable, Identifier> ids = tableIds;
        if (ids == null) {
            Map<LootTable, Identifier> built = new IdentityHashMap<>();
            context.getLevel().getServer().reloadableRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE).listElements().forEach(holder -> built.put(holder.value(), holder.key().identifier()));
            tableIds = ids = built;
        }
        return ids.getOrDefault(table, LootTableIdCondition.UNKNOWN_LOOT_TABLE);
    }

    private static List<Pending> load(ResourceManager manager) {
        List<Pending> result = new ArrayList<>();
        for (Map.Entry<Identifier, Resource> file : FILES.listMatchingResources(manager).entrySet()) {
            Identifier id = FILES.fileToId(file.getKey());
            try (Reader reader = file.getValue().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                if (json.isJsonObject() && json.getAsJsonObject().has("entries") && !json.getAsJsonObject().has("type")) {
                    continue; // NeoForge 26.1 global_loot_modifiers.json index; every file is loaded now.
                }
                result.add(new Pending(id, ConditionalJson.read(json)));
            } catch (Exception e) {
                LOGGER.error("Couldn't read loot modifier {}", id, e);
            }
        }
        return result;
    }

    private record Pending(Identifier id, ConditionalJson json) {
    }

    private record Entry(Identifier id, IGlobalLootModifier modifier) {
    }

    private static final class Listener implements PreparableReloadListener {
        @Override
        public CompletableFuture<Void> reload(SharedState sharedState, Executor backgroundExecutor, PreparationBarrier barrier, Executor gameExecutor) {
            return CompletableFuture.supplyAsync(() -> load(sharedState.resourceManager()), backgroundExecutor).thenCompose(barrier::wait).thenAcceptAsync(loaded -> pending = List.copyOf(loaded),
                    gameExecutor);
        }
    }
}
