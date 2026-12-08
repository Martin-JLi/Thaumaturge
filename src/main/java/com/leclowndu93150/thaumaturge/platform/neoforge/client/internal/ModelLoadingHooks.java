package com.leclowndu93150.thaumaturge.platform.neoforge.client.internal;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.ModelEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.UnbakedModelLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.standalone.StandaloneModelKey;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.standalone.UnbakedStandaloneModel;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/** Model loading glue: NeoForge unbaked model loaders and standalone models on top of Fabric's model loading API. */
@ApiStatus.Internal
public final class ModelLoadingHooks {
    private static final Map<Identifier, UnbakedModelLoader<?>> LOADERS = new HashMap<>();

    private ModelLoadingHooks() {}

    /** Posts {@link ModelEvent.RegisterLoaders} once and registers the standalone model plugin. */
    public static void init() {
        ModLoader.postEvent(new ModelEvent.RegisterLoaders(LOADERS));
        // Fabric initializes plugins on every model reload, matching NeoForge which posts RegisterStandalone per reload.
        ModelLoadingPlugin.register(context -> {
            Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models = new LinkedHashMap<>();
            ModLoader.postEvent(new ModelEvent.RegisterStandalone(models));
            models.forEach((key, model) -> addStandalone(context, key, model));
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> void addStandalone(ModelLoadingPlugin.Context context, StandaloneModelKey<T> key, UnbakedStandaloneModel<?> model) {
        UnbakedStandaloneModel<T> typed = (UnbakedStandaloneModel<T>) model;
        context.addModel(key.fabricKey(), new UnbakedExtraModel<T>() {
            @Override
            public void resolveDependencies(Resolver resolver) {
                typed.resolveDependencies(resolver);
            }

            @Override
            public T bake(ModelBaker baker) {
                return typed.bake(baker, key::getName);
            }
        });
    }

    /** Deserializes a model with a NeoForge {@code "loader"} key, or returns {@code null} if the key is absent. */
    public static @Nullable UnbakedModel tryLoad(JsonElement json, JsonDeserializationContext context) {
        if (!json.isJsonObject()) {
            return null;
        }
        JsonObject object = json.getAsJsonObject();
        if (!object.has("loader")) {
            return null;
        }
        Identifier id = Identifier.parse(GsonHelper.getAsString(object, "loader"));
        UnbakedModelLoader<?> loader = LOADERS.get(id);
        if (loader == null) {
            throw new JsonParseException("Unknown loader: " + id);
        }
        return loader.read(object, context);
    }
}
