package com.leclowndu93150.thaumaturge.content.legacy;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.List;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.fabricmc.fabric.api.event.registry.DynamicRegistryView;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import com.leclowndu93150.thaumaturge.platform.bus.api.IEventBus;

public final class LegacyRegistryAliases {
    private static final List<RenamedEntry> RENAMES = List.of(new RenamedEntry(Registries.ITEM, TTIds.rl("turret_bore"), TTIds.rl("arcane_bore")));

    private LegacyRegistryAliases() {}

    public static void register(IEventBus modBus) {
        // Fabric registers eagerly, so alias what is already registered and catch later additions per registry.
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
            alias(registry);
            aliasLaterEntries(registry);
        }
        // Datapack (per-world) registries are frozen by the time the server starts on Fabric, so alias their
        // entries while they are being loaded instead.
        DynamicRegistrySetupCallback.EVENT.register(view -> view.stream().forEach(registry -> aliasDynamicEntries(view, registry)));
    }

    private static <T> void aliasDynamicEntries(DynamicRegistryView view, Registry<T> registry) {
        view.registerEntryAdded(registry.key(), (rawId, id, object) -> {
            aliasLegacyNamespace(registry, id);
            aliasRenames(registry);
        });
    }

    private static <T> void aliasLaterEntries(Registry<T> registry) {
        RegistryEntryAddedCallback.event(registry).register((rawId, id, object) -> {
            aliasLegacyNamespace(registry, id);
            aliasRenames(registry);
        });
    }

    private static void alias(Registry<?> registry) {
        for (Identifier id : List.copyOf(registry.keySet())) {
            aliasLegacyNamespace(registry, id);
        }
        aliasRenames(registry);
    }

    private static void aliasLegacyNamespace(Registry<?> registry, Identifier id) {
        if (!TTIds.MODID.equals(id.getNamespace())) {
            return;
        }
        Identifier legacy = Identifier.fromNamespaceAndPath(LegacyIds.LEGACY_NAMESPACE, id.getPath());
        // Fabric's containsKey also follows existing aliases.
        if (!registry.containsKey(legacy)) {
            addAlias(registry, legacy, id);
        }
    }

    private static void aliasRenames(Registry<?> registry) {
        for (RenamedEntry rename : RENAMES) {
            if (!registry.key().equals(rename.registry()) || !registry.containsKey(rename.current())) {
                continue;
            }
            if (registry.containsKey(rename.legacy())) {
                continue;
            }
            addAlias(registry, rename.legacy(), rename.current());
        }
    }

    private static void addAlias(Registry<?> registry, Identifier legacy, Identifier current) {
        try {
            registry.addAlias(legacy, current);
        } catch (IllegalStateException frozen) {
            // A registry that is already frozen cannot take aliases; old ids for it simply stay unresolved.
        }
    }

    private record RenamedEntry(ResourceKey<? extends Registry<?>> registry, Identifier legacy, Identifier current) {
    }
}
