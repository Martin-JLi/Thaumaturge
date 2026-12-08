package com.leclowndu93150.thaumaturge.content.wands.assembly;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber(modid = TTIds.MODID)
public final class WandAssemblyPackEvents {
    private WandAssemblyPackEvents() {}

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        event.addRepositorySource(consumer -> {
            PackLocationInfo location = new PackLocationInfo(TTIds.MODID + "_wand_assembly", Component.literal("Thaumaturge Wand Assembly"), PackSource.BUILT_IN, Optional.empty());
            // NeoForge's hidden-pack flag has no vanilla/Fabric equivalent; the pack stays required and fixed instead.
            Pack.Metadata metadata = new Pack.Metadata(Component.literal("Wand assembly recipes derived from the cap and rod registries"), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(),
                    List.of());
            PackSelectionConfig config = new PackSelectionConfig(true, Pack.Position.BOTTOM, false);
            consumer.accept(new Pack(location, new AssemblySupplier(), metadata, config));
        });
    }

    private static final class AssemblySupplier implements Pack.ResourcesSupplier {
        @Override
        public PackMetadataResources openMetadata(PackLocationInfo info) {
            return new WandAssemblyPackResources(info);
        }

        @Override
        public Stream<PackResources> openResources(PackLocationInfo info, Pack.Metadata metadata) {
            return Stream.of(new WandAssemblyPackResources(info));
        }
    }
}
