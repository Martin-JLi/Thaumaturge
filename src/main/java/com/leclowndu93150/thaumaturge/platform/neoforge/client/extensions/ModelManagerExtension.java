package com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.standalone.StandaloneModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import org.jspecify.annotations.Nullable;

/** Injected into {@code ModelManager}: NeoForge's standalone model accessor, backed by Fabric extra models. */
public interface ModelManagerExtension {
    default <T> @Nullable T getStandaloneModel(StandaloneModelKey<T> key) {
        return ((FabricModelManager) this).getModel(key.fabricKey());
    }
}
