package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IEntityExtension;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExtension {
    private static final String PERSISTENT_DATA_KEY = "NeoForgeData";

    @Unique
    private @Nullable CompoundTag thaumaturge$persistentData;
    @Unique
    private boolean thaumaturge$addedToLevel;

    @Override
    public CompoundTag getPersistentData() {
        if (this.thaumaturge$persistentData == null) {
            this.thaumaturge$persistentData = new CompoundTag();
        }
        return this.thaumaturge$persistentData;
    }

    @Override
    public final boolean isAddedToLevel() {
        return this.thaumaturge$addedToLevel;
    }

    @Override
    public void onAddedToLevel() {
        this.thaumaturge$addedToLevel = true;
    }

    @Override
    public void onRemovedFromLevel() {
        this.thaumaturge$addedToLevel = false;
    }

    @Inject(method = "saveWithoutId", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V"))
    private void thaumaturge$savePersistentData(ValueOutput output, CallbackInfo ci) {
        output.storeNullable(PERSISTENT_DATA_KEY, CompoundTag.CODEC, this.thaumaturge$persistentData);
    }

    @Inject(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueInput;)V"))
    private void thaumaturge$loadPersistentData(ValueInput input, CallbackInfo ci) {
        input.read(PERSISTENT_DATA_KEY, CompoundTag.CODEC).ifPresent(data -> this.thaumaturge$persistentData = data);
    }
}
