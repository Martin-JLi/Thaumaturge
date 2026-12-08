package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.ExtensionHooks;
import com.leclowndu93150.thaumaturge.platform.extensions.IItemEntityExtension;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity implements IItemEntityExtension {
    private static final int DEFAULT_LIFETIME = 6000;

    @Shadow
    private int age;

    @Unique
    private int thaumaturge$lifespan = DEFAULT_LIFETIME;

    private ItemEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public int getLifespan() {
        return this.thaumaturge$lifespan;
    }

    @Override
    public void setLifespan(int lifespan) {
        this.thaumaturge$lifespan = lifespan;
    }

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void thaumaturge$initLifespan(Level level, double x, double y, double z, ItemStack stack, CallbackInfo ci) {
        this.thaumaturge$lifespan = stack.getEntityLifespan(level);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;DDD)V", at = @At("TAIL"))
    private void thaumaturge$initLifespan(Level level, double x, double y, double z, ItemStack stack, double dx, double dy, double dz, CallbackInfo ci) {
        this.thaumaturge$lifespan = stack.getEntityLifespan(level);
    }

    /**
     * NeoForge: expire at the item-controlled lifespan, letting {@code ItemExpireEvent} extend it first. Done as a
     * RETURN inject rather than a {@code @ModifyConstant} on vanilla's 6000-tick check, because Architectury redirects
     * that same constant and the conflict made Mixin skip ours (so the expire event never fired). Vanilla's own
     * 6000-tick despawn still applies on top, so lifespans longer than that are capped there.
     */
    @Inject(method = "tick", at = @At("RETURN"))
    private void thaumaturge$expireAtLifespan(CallbackInfo ci) {
        if (this.level().isClientSide() || this.isRemoved() || this.age < this.thaumaturge$lifespan) {
            return;
        }
        int extra = ExtensionHooks.itemExpireHandler.applyAsInt((ItemEntity) (Object) this);
        this.thaumaturge$lifespan = Mth.clamp(this.thaumaturge$lifespan + extra, 0, Short.MAX_VALUE - 1);
        if (this.age >= this.thaumaturge$lifespan) {
            this.discard();
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void thaumaturge$saveLifespan(ValueOutput output, CallbackInfo ci) {
        output.putInt("Lifespan", this.thaumaturge$lifespan);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void thaumaturge$loadLifespan(ValueInput input, CallbackInfo ci) {
        this.thaumaturge$lifespan = input.getIntOr("Lifespan", DEFAULT_LIFETIME);
    }
}
