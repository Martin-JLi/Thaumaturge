package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin<T extends EntityAccess> {
    /**
     * NeoForge calls {@code onAddedToLevel} after server-side entity additions (fresh entities, players, chunk loads).
     * This is the common choke point; unlike NeoForge, chunk-loaded entities whose addition failed are not marked.
     */
    @Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("RETURN"))
    private void thaumaturge$onAddedToLevel(T entity, boolean loaded, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && entity instanceof Entity actual) {
            actual.onAddedToLevel();
        }
    }
}
