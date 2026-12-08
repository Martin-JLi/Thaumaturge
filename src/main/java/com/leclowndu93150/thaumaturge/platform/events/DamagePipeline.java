package com.leclowndu93150.thaumaturge.platform.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.CommonHooks;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.damagesource.DamageContainer;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Reimplements NeoForge's damage container stack ({@code LivingEntity#damageContainers}) used by
 * {@code LivingIncomingDamageEvent}, {@code LivingShieldBlockEvent} and {@code LivingDamageEvent.Pre/Post}.
 */
public final class DamagePipeline {
    private DamagePipeline() {}

    /** Implemented on {@link LivingEntity} by the events mixin. */
    public interface Holder {
        Deque<DamageContainer> thaumaturge$damageContainers();
    }

    public static Deque<DamageContainer> stack(LivingEntity entity) {
        return ((Holder) entity).thaumaturge$damageContainers();
    }

    public static Deque<DamageContainer> newStack() {
        return new ArrayDeque<>();
    }

    /** Current container, or a detached one when damage is applied outside {@code hurtServer}. */
    public static DamageContainer current(LivingEntity entity, DamageSource source, float damage) {
        DamageContainer container = stack(entity).peek();
        return container != null ? container : new DamageContainer(source, damage);
    }

    /** Armor reduction step of {@code actuallyHurt}; returns the damage after the (possibly modified) reduction. */
    public static float afterArmor(LivingEntity entity, DamageSource source, float before, float after) {
        DamageContainer container = stack(entity).peek();
        if (container == null) {
            return after;
        }
        container.setReduction(DamageContainer.Reduction.ARMOR, before - after);
        return container.getNewDamage();
    }

    /**
     * Magic (enchantment + effect) reduction step of {@code actuallyHurt}, followed by {@code LivingDamageEvent.Pre}.
     * NeoForge records mob effects and enchantments as separate reductions; here the combined magic reduction is
     * recorded under {@link DamageContainer.Reduction#ENCHANTMENTS}.
     */
    public static float afterMagicAndPre(LivingEntity entity, DamageSource source, float before, float after) {
        DamageContainer container = stack(entity).peek();
        if (container == null) {
            return after;
        }
        container.setReduction(DamageContainer.Reduction.ENCHANTMENTS, before - after);
        float damage = CommonHooks.onLivingDamagePre(entity, container);
        container.captureInflictedDamage();
        return damage;
    }
}
