package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.google.common.base.Preconditions;
import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.UnbakedModelLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.standalone.StandaloneModelKey;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.standalone.UnbakedStandaloneModel;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

/**
 * Houses events related to models.
 *
 * <p>On Fabric, {@link RegisterStandalone} is posted from a Fabric {@code ModelLoadingPlugin} on every model reload and
 * {@link RegisterLoaders} once during client initialization. NeoForge's {@code ModifyBakingResult} and
 * {@code BakingCompleted} are not provided (Thaumaturge does not use them; Fabric's {@code ModelModifier} events cover
 * the same use cases).
 */
public abstract class ModelEvent extends Event {
    @ApiStatus.Internal
    protected ModelEvent() {}

    /** Allows users to register their own standalone models. */
    public static class RegisterStandalone extends ModelEvent implements IModBusEvent {
        private final Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> modelMap;

        @ApiStatus.Internal
        public RegisterStandalone(Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> modelMap) {
            this.modelMap = modelMap;
        }

        public <T> void register(StandaloneModelKey<T> modelKey, UnbakedStandaloneModel<T> baker) {
            modelMap.put(modelKey, baker);
        }
    }

    /** Allows users to register their own {@link UnbakedModelLoader unbaked model loaders} (JSON key {@code "loader"}). */
    public static class RegisterLoaders extends ModelEvent implements IModBusEvent {
        private final Map<Identifier, UnbakedModelLoader<?>> loaders;

        @ApiStatus.Internal
        public RegisterLoaders(Map<Identifier, UnbakedModelLoader<?>> loaders) {
            this.loaders = loaders;
        }

        public void register(Identifier key, UnbakedModelLoader<?> loader) {
            Preconditions.checkArgument(!loaders.containsKey(key), "Unbaked model loader already registered: " + key);
            loaders.put(key, loader);
        }
    }
}
