package com.leclowndu93150.thaumaturge.platform.neoforge.client.model.block;

import com.mojang.serialization.MapCodec;

/**
 * Base interface for custom block state models.
 *
 * <p>On Fabric this extends Fabric's {@link net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel},
 * so models registered via {@link com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterBlockStateModels}
 * are (de)serialized by Fabric's blockstate codec, which dispatches on the {@code "fabric:type"} key (NeoForge uses
 * {@code "type"}).
 */
public interface CustomUnbakedBlockStateModel extends net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel {
    @Override
    MapCodec<? extends CustomUnbakedBlockStateModel> codec();
}
