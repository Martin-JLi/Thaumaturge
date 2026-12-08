package com.leclowndu93150.thaumaturge.platform.neoforge.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;

/**
 * Entities implementing this interface get extra data sent alongside their spawn packet. The data is carried by
 * {@link com.leclowndu93150.thaumaturge.platform.neoforge.network.payload.AdvancedAddEntityPayload}, added to the
 * pairing bundle right after the add-entity packet (see {@code ServerEntityMixin}).
 */
public interface IEntityWithComplexSpawn {
    void writeSpawnData(RegistryFriendlyByteBuf buffer);

    void readSpawnData(RegistryFriendlyByteBuf additionalData);
}
