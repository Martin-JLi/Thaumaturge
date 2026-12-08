package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

/**
 * Allows users to register custom {@link KeyMapping}s and categories. Fired once on the mod bus during client
 * initialization; mappings are forwarded to Fabric's {@link KeyMappingHelper}.
 */
public class RegisterKeyMappingsEvent extends Event implements IModBusEvent {
    private final Set<Identifier> moddedCategories = new HashSet<>();

    @ApiStatus.Internal
    public RegisterKeyMappingsEvent() {}

    public void register(KeyMapping key) {
        KeyMappingHelper.registerKeyMapping(key);
    }

    /** Registers a category; categories are records, so the registered instance equals the passed one. */
    public void registerCategory(KeyMapping.Category category) {
        if (!this.moddedCategories.add(category.id())) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "KeyMapping.Category '%s' is already registered.", category.id()));
        }
        KeyMapping.Category.register(category.id());
    }
}
