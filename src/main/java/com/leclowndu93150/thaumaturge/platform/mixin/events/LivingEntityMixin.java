package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.events.DamagePipeline;
import com.leclowndu93150.thaumaturge.platform.events.DropCapture;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.damagesource.DamageContainer;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingShieldBlockEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge's LivingEntity event patches (damage pipeline, death, drops, fall, effects, equipment, item use, jump). */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin implements DamagePipeline.Holder {
    @Shadow
    protected boolean dead;
    @Shadow
    protected float lastHurt;
    @Shadow
    public int damageCooldownTime;
    @Shadow
    protected int lastHurtByPlayerMemoryTime;
    @Shadow
    protected ItemStack useItem;
    @Shadow
    @Final
    private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

    @Shadow
    protected abstract void onEffectsRemoved(Collection<MobEffectInstance> effects);

    @Shadow
    protected abstract void blockUsingItem(ServerLevel level, LivingEntity attacker, DamageSource source, float damage, boolean fullyBlocked);

    @Unique
    private final Deque<DamageContainer> thaumaturge$damageContainers = DamagePipeline.newStack();

    @Override
    public Deque<DamageContainer> thaumaturge$damageContainers() {
        return this.thaumaturge$damageContainers;
    }

    @Unique
    private LivingEntity thaumaturge$self() {
        return (LivingEntity) (Object) this;
    }

    // ---- Damage pipeline -------------------------------------------------------------------------------------

    /** Guarantees every container pushed during this call is popped, whichever return path vanilla takes. */
    @WrapMethod(method = "hurtServer")
    private boolean thaumaturge$scopeDamageContainers(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        int depth = this.thaumaturge$damageContainers.size();
        try {
            return original.call(level, source, damage);
        } finally {
            while (this.thaumaturge$damageContainers.size() > depth) {
                this.thaumaturge$damageContainers.pop();
            }
        }
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z", ordinal = 0), cancellable = true)
    private void thaumaturge$incomingDamage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalFloatRef damageRef) {
        // Neo: avoid negative base damage being passed through
        if (damageRef.get() < 0.0F) {
            cir.setReturnValue(false);
            return;
        }
        DamageContainer container = new DamageContainer(source, damageRef.get());
        this.thaumaturge$damageContainers.push(container);
        if (CommonHooks.onEntityIncomingDamage(this.thaumaturge$self(), container)) {
            cir.setReturnValue(false);
            return;
        }
        damageRef.set(container.getNewDamage());
    }

    @Inject(method = "hurtServer", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;damageCooldownTime:I", ordinal = 0))
    private void thaumaturge$syncContainerDamage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) float currentDamage) {
        DamageContainer container = this.thaumaturge$damageContainers.peek();
        if (container != null) {
            container.setNewDamage(Math.max(0.0F, currentDamage));
        }
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V", ordinal = 0))
    private void thaumaturge$invulnerableHurt(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        DamageContainer container = this.thaumaturge$damageContainers.peek();
        if (container != null) {
            container.setShouldCauseSideEffects(false);
            container.setPostAttackInvulnerabilityTicks(this.damageCooldownTime);
            container.setReduction(DamageContainer.Reduction.INVULNERABILITY, this.lastHurt);
        }
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V", ordinal = 1, shift = At.Shift.AFTER))
    private void thaumaturge$applyInvulnerabilityTicks(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        DamageContainer container = this.thaumaturge$damageContainers.peek();
        if (container != null) {
            this.damageCooldownTime = container.getPostAttackInvulnerabilityTicks();
        }
    }

    @Inject(method = "hurtServer", at = @At("TAIL"))
    private void thaumaturge$damagePost(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        DamageContainer container = this.thaumaturge$damageContainers.peek();
        if (container != null) {
            CommonHooks.onLivingDamagePost(this.thaumaturge$self(), container);
        }
    }

    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float thaumaturge$armorReduction(float after, @Local(argsOnly = true) DamageSource source, @Local(argsOnly = true) float before) {
        return DamagePipeline.afterArmor(this.thaumaturge$self(), source, before, after);
    }

    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float thaumaturge$magicReductionAndPre(float after, @Local(argsOnly = true) DamageSource source, @Local(argsOnly = true) float before) {
        return DamagePipeline.afterMagicAndPre(this.thaumaturge$self(), source, before, after);
    }

    /** Reimplementation of applyItemBlocking with NeoForge's LivingShieldBlockEvent (bypass check moved into the event). */
    @Inject(method = "applyItemBlocking", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$shieldBlock(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = this.thaumaturge$self();
        if (damage <= 0.0F) {
            cir.setReturnValue(0.0F);
            return;
        }
        ItemStack blockingWith = self.getItemBlockingWith();
        if (blockingWith == null) {
            cir.setReturnValue(0.0F);
            return;
        }
        BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks == null || source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
            cir.setReturnValue(0.0F);
            return;
        }
        Vec3 sourcePosition = source.getSourcePosition();
        double angle;
        if (sourcePosition != null) {
            Vec3 viewVector = Entity.calculateViewVector(0.0F, self.getYHeadRot());
            Vec3 vectorTo = sourcePosition.subtract(self.position());
            vectorTo = new Vec3(vectorTo.x, 0.0, vectorTo.z).normalize();
            angle = Math.acos(vectorTo.dot(viewVector));
        } else {
            angle = (float) Math.PI;
        }

        float damageBlocked = blocksAttacks.resolveBlockedDamage(source, damage, angle);
        DamageContainer container = DamagePipeline.current(self, source, damage);
        boolean originalBlocked = !blocksAttacks.bypassedBy().map(t -> t.contains(source.typeHolder())).orElse(false);
        LivingShieldBlockEvent event = CommonHooks.onDamageBlock(self, container, damageBlocked, originalBlocked);
        if (!event.getBlocked()) {
            cir.setReturnValue(0.0F);
            return;
        }
        damageBlocked = event.getBlockedDamage();
        container.setBlockedDamage(event);
        int shieldDamage = event.shieldDamage();
        if (shieldDamage < 0) {
            blocksAttacks.hurtBlockingItem(self.level(), blockingWith, self, self.getUsedItemHand(), damageBlocked);
        } else if (self instanceof Player player) {
            // Neo: fixed shield damage supplied by the event
            if (!self.level().isClientSide()) {
                player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(blockingWith.getItem()));
            }
            if (shieldDamage > 0) {
                blockingWith.hurtAndBreak(shieldDamage, self, self.getUsedItemHand().asEquipmentSlot());
            }
        }
        if (damageBlocked > 0.0F && !source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity livingEntity) {
            this.blockUsingItem(level, livingEntity, source, damage, damageBlocked >= damage);
        }
        cir.setReturnValue(damageBlocked);
    }

    // ---- Death and drops ---------------------------------------------------------------------------------------

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$livingDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity self = this.thaumaturge$self();
        if (!self.isRemoved() && !this.dead && CommonHooks.onLivingDeath(self, source)) {
            ci.cancel();
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void thaumaturge$startCapturingDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
        ((DropCapture) this).thaumaturge$captureDrops(new ArrayList<>());
    }

    @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
    private void thaumaturge$livingDrops(ServerLevel level, DamageSource source, CallbackInfo ci) {
        Collection<ItemEntity> drops = ((DropCapture) this).thaumaturge$captureDrops(null);
        if (drops != null && !CommonHooks.onLivingDrops(this.thaumaturge$self(), source, drops, this.lastHurtByPlayerMemoryTime > 0)) {
            drops.forEach(level::addFreshEntity);
        }
    }

    @WrapOperation(method = "drop", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean thaumaturge$captureDrop(Level level, Entity entity, Operation<Boolean> original) {
        return DropCapture.tryCapture(this.thaumaturge$self(), entity) || original.call(level, entity);
    }

    @ModifyArg(method = "dropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"), index = 2)
    private int thaumaturge$experienceDrop(int amount) {
        LivingEntity self = this.thaumaturge$self();
        return EventHooks.getExperienceDrop(self, self.getLastHurtByPlayer(), amount);
    }

    // ---- Fall / jump -------------------------------------------------------------------------------------------

    @Inject(method = "causeFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;causeFallDamage(DFLnet/minecraft/world/damagesource/DamageSource;)Z"), cancellable = true)
    private void thaumaturge$livingFall(double fallDistance, float damageModifier, DamageSource damageSource, CallbackInfoReturnable<Boolean> cir, @Local(name = "effectiveFallDistance") LocalDoubleRef effectiveFallDistance, @Local(argsOnly = true) LocalFloatRef damageModifierRef) {
        var event = CommonHooks.onLivingFall(this.thaumaturge$self(), effectiveFallDistance.get(), damageModifierRef.get());
        if (event.isCanceled()) {
            cir.setReturnValue(false);
            return;
        }
        effectiveFallDistance.set(event.getDistance());
        damageModifierRef.set(event.getDamageMultiplier());
    }

    @Inject(method = "jumpFromGround", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;needsSync:Z", shift = At.Shift.AFTER))
    private void thaumaturge$livingJump(CallbackInfo ci) {
        CommonHooks.onLivingJump(this.thaumaturge$self());
    }

    // ---- Effects -----------------------------------------------------------------------------------------------

    @Inject(method = "removeEffect", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$effectRemove(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        if (EventHooks.onEffectRemoved(this.thaumaturge$self(), effect)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "removeAllEffects", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Maps;newHashMap(Ljava/util/Map;)Ljava/util/HashMap;"), cancellable = true)
    private void thaumaturge$effectRemoveAll(CallbackInfoReturnable<Boolean> cir) {
        // Neo: build the removed set one by one so listeners can veto individual effects
        Map<Holder<MobEffect>, MobEffectInstance> copy = new HashMap<>(this.activeEffects.size());
        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : this.activeEffects.entrySet()) {
            if (!EventHooks.onEffectRemoved(this.thaumaturge$self(), entry.getValue())) {
                copy.put(entry.getKey(), entry.getValue());
            }
        }
        copy.keySet().forEach(this.activeEffects::remove);
        this.onEffectsRemoved(copy.values());
        cir.setReturnValue(true);
    }

    // ---- Equipment / item use ----------------------------------------------------------------------------------

    @ModifyExpressionValue(method = "collectEquipmentChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;equipmentHasChanged(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean thaumaturge$equipmentChange(boolean changed, @Local EquipmentSlot slot, @Local(name = "previous") ItemStack previous, @Local(name = "current") ItemStack current) {
        if (changed) {
            NeoForge.EVENT_BUS.post(new LivingEquipmentChangeEvent(this.thaumaturge$self(), slot, previous, current));
        }
        return changed;
    }

    @WrapOperation(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack thaumaturge$useItemFinish(ItemStack stack, Level level, LivingEntity entity, Operation<ItemStack> original) {
        ItemStack copy = stack.copy();
        ItemStack result = original.call(stack, level, entity);
        return EventHooks.onItemUseFinish(entity, copy, entity.getUseItemRemainingTicks(), result);
    }
}
