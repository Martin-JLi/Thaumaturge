package com.leclowndu93150.thaumaturge.platform.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

/**
 * The config data currently bound to a {@link ModConfig}. {@code path} is null for configs received from a server,
 * which are kept in memory only.
 */
public record LoadedConfig(CommentedConfig config, @Nullable Path path, ModConfig modConfig) {
    /** Writes the config to disk (if file-backed) and fires {@code ModConfigEvent.Reloading}. */
    public void save() {
        ConfigTracker.save(this);
    }
}
