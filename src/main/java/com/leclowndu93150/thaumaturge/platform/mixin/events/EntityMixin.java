package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.events.DropCapture;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Collection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class EntityMixin implements DropCapture {
    @Unique
    private @Nullable Collection<ItemEntity> thaumaturge$captureDrops;

    @Override
    public @Nullable Collection<ItemEntity> thaumaturge$captureDrops() {
        return this.thaumaturge$captureDrops;
    }

    @Override
    public @Nullable Collection<ItemEntity> thaumaturge$captureDrops(@Nullable Collection<ItemEntity> value) {
        Collection<ItemEntity> previous = this.thaumaturge$captureDrops;
        this.thaumaturge$captureDrops = value;
        return previous;
    }

    @WrapOperation(method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean thaumaturge$captureSpawnAtLocation(ServerLevel level, Entity entity, Operation<Boolean> original) {
        return DropCapture.tryCapture((Entity) (Object) this, entity) || original.call(level, entity);
    }

    @WrapOperation(method = "rideTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private void thaumaturge$rideTickEvents(Entity entity, Operation<Void> original) {
        if (!EventHooks.fireEntityTickPre(entity).isCanceled()) {
            original.call(entity);
            EventHooks.fireEntityTickPost(entity);
        }
    }
}
