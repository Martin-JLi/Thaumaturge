package com.leclowndu93150.thaumaturge.platform.events;

import java.util.Collection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.jspecify.annotations.Nullable;

/** NeoForge's {@code Entity#captureDrops}, implemented on {@link Entity} by the events mixin. */
public interface DropCapture {
    @Nullable
    Collection<ItemEntity> thaumaturge$captureDrops();

    @Nullable
    Collection<ItemEntity> thaumaturge$captureDrops(@Nullable Collection<ItemEntity> value);

    static boolean tryCapture(Entity entity, Entity dropped) {
        if (dropped instanceof ItemEntity item) {
            Collection<ItemEntity> capture = ((DropCapture) entity).thaumaturge$captureDrops();
            if (capture != null) {
                capture.add(item);
                return true;
            }
        }
        return false;
    }
}
