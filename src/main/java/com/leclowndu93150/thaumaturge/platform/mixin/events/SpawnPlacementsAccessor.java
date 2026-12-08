package com.leclowndu93150.thaumaturge.platform.mixin.events;

import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SpawnPlacements.class)
public interface SpawnPlacementsAccessor {
    @Accessor("DATA_BY_TYPE")
    static Map<EntityType<?>, Object> thaumaturge$getDataByType() {
        throw new AssertionError();
    }
}
