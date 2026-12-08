package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

/**
 * Event for registering {@link CustomUnbakedBlockStateModel} codecs. Fired once on the mod bus during client
 * initialization; codecs are forwarded to Fabric's custom block state model registry.
 *
 * <p>NeoForge's {@code registerDefinition} (custom block model definitions) is not supported.
 */
public class RegisterBlockStateModels extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterBlockStateModels() {}

    public void registerModel(Identifier location, MapCodec<? extends CustomUnbakedBlockStateModel> codec) {
        net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel.register(location, codec);
    }
}
