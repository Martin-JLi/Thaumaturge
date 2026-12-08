package com.leclowndu93150.thaumaturge.platform.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.FMLClientSetupEvent;
import com.leclowndu93150.thaumaturge.platform.mixin.client.MenuScreensAccessor;
import com.leclowndu93150.thaumaturge.platform.mixin.client.RecipeMapInvoker;
import com.leclowndu93150.thaumaturge.platform.mixin.client.RenderPipelinesAccessor;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.AddClientReloadListenersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ClientTickEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.EntityRenderersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RecipesReceivedEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterBlockStateModels;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterColorHandlersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterFluidModelsEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterGuiLayersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterKeyMappingsEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterMenuScreensEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterParticleProvidersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterRenderPipelinesEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterSpecialModelRendererEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ScreenEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.common.ClientExtensionsManager;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.ModelLoadingHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.item.TrimmedArmorModel;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ColorResolverRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ColorResolver;
import org.jspecify.annotations.Nullable;

/**
 * Drives the NeoForge client event model on Fabric: posts the client mod-bus registration events during client
 * initialization (forwarding registrations to Fabric registries or vanilla id mappers) and bridges game-bus client
 * events from Fabric callbacks. Events that need exact vanilla injection points are fired by the mixins in
 * {@code platform.mixin.client}.
 */
public final class ClientEventBridge {
    private static final Map<Class<? extends TooltipComponent>, Function<TooltipComponent, ClientTooltipComponent>> TOOLTIP_FACTORIES = new HashMap<>();
    private static boolean initialized;
    private static @Nullable BlockColors pendingBlockColors;

    private ClientEventBridge() {}

    public static void init() {
        registerGameEvents();
        postRegistrationEvents();
        initialized = true;
        if (pendingBlockColors != null) {
            ModLoader.postEvent(new RegisterColorHandlersEvent.BlockTintSources(pendingBlockColors));
            pendingBlockColors = null;
        }
        ModLoader.postEvent(new FMLClientSetupEvent());
    }

    /** Called from {@code BlockColorsMixin}; defers the event if client initialization has not run yet. */
    public static void onBlockColorsCreated(BlockColors colors) {
        if (initialized) {
            ModLoader.postEvent(new RegisterColorHandlersEvent.BlockTintSources(colors));
        } else {
            pendingBlockColors = colors;
        }
    }

    private static void registerGameEvents() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));

        // NeoForge syncs recipes with its own payload; on Fabric the recipe sync API delivers the recipes whose
        // serializers were registered with RecipeSynchronization (done on the common side).
        ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> {
            ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> byType = ImmutableMultimap.builder();
            ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey = ImmutableMap.builder();
            Set<RecipeType<?>> types = new LinkedHashSet<>();
            for (RecipeHolder<?> holder : recipes.recipes()) {
                RecipeType<?> type = holder.value().getType();
                types.add(type);
                byType.put(type, holder);
                byKey.put(holder.id(), holder);
            }
            NeoForge.EVENT_BUS.post(new RecipesReceivedEvent(types, RecipeMapInvoker.thaumaturge$create(byType.build(), byKey.buildKeepingLast())));
        });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> ScreenEvents.afterExtract(screen)
                .register((s, graphics, mouseX, mouseY, partialTick) -> NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Post(s, graphics, mouseX, mouseY, partialTick))));

        ClientTooltipComponentCallback.EVENT.register(data -> {
            Function<TooltipComponent, ClientTooltipComponent> factory = TOOLTIP_FACTORIES.get(data.getClass());
            return factory != null ? factory.apply(data) : null;
        });
    }

    private static void postRegistrationEvents() {
        ClientExtensionsManager.init();
        ModLoader.postEvent(new RegisterMenuScreensEvent(MenuScreensAccessor.thaumaturge$getScreens()));
        ModLoader.postEvent(new AddClientReloadListenersEvent());
        ModLoader.postEvent(new EntityRenderersEvent.RegisterLayerDefinitions());
        ModLoader.postEvent(new EntityRenderersEvent.RegisterRenderers());
        ModLoader.postEvent(new RegisterRenderStateModifiersEvent());
        ModLoader.postEvent(new RegisterClientTooltipComponentFactoriesEvent(TOOLTIP_FACTORIES));

        ImmutableList.Builder<ColorResolver> resolvers = ImmutableList.builder();
        ModLoader.postEvent(new RegisterColorHandlersEvent.ColorResolvers(resolvers));
        resolvers.build().forEach(ColorResolverRegistry::register);

        ModLoader.postEvent(new RegisterRenderPipelinesEvent(ClientEventBridge::registerPipeline));

        // Vanilla bootstraps these id mappers in Main before Fabric entrypoints run; registering later is fine as they
        // are only read when models are loaded.
        ModLoader.postEvent(new RegisterSpecialModelRendererEvent(SpecialModelRenderers.ID_MAPPER));
        ModLoader.postEvent(new RegisterColorHandlersEvent.ItemTintSources(ItemTintSources.ID_MAPPER));
        ModLoader.postEvent(new RegisterConditionalItemModelPropertyEvent(ConditionalItemModelProperties.ID_MAPPER));
        ItemModels.ID_MAPPER.put(TrimmedArmorModel.TYPE, TrimmedArmorModel.Unbaked.MAP_CODEC);

        ModLoader.postEvent(new RegisterBlockStateModels());
        ModelLoadingHooks.init();
        ModLoader.postEvent(new RegisterFluidModelsEvent());
        ModLoader.postEvent(new RegisterParticleProvidersEvent());
        ModLoader.postEvent(new RegisterKeyMappingsEvent());
        ModLoader.postEvent(new RegisterGuiLayersEvent());
        ModLoader.postEvent(new RegisterPictureInPictureRenderersEvent());
    }

    private static void registerPipeline(RenderPipeline pipeline, boolean optional) {
        Map<Identifier, RenderPipeline> registry = optional ? RenderPipelinesAccessor.thaumaturge$getOptionalPipelines() : RenderPipelinesAccessor.thaumaturge$getPipelines();
        if (registry.putIfAbsent(pipeline.getLocation(), pipeline) != null) {
            throw new IllegalStateException("Duplicate RenderPipeline registration for location: " + pipeline.getLocation());
        }
    }
}
