package com.leclowndu93150.thaumaturge.content.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Pre-26.3 {@code LivingEntity} swing/drop behaviour, which vanilla 26.3 changed. */
public final class EntityActions {
    private EntityActions() {}

    /** {@code LivingEntity#swing(InteractionHand)}: the swing duration comes from the held item's interact animation. */
    public static void swing(LivingEntity entity, InteractionHand hand) {
        swing(entity, hand, false);
    }

    public static void swing(LivingEntity entity, InteractionHand hand, boolean sendToSwingingEntity) {
        entity.swing(hand, entity.getItemInHand(hand).getInteractAnimation(), sendToSwingingEntity);
    }

    /** {@code Player#drop(ItemStack, boolean)}: drops at the entity without the server-side swing 26.3 added. */
    public static @Nullable ItemEntity drop(LivingEntity entity, ItemStack stack, boolean thrownFromHand) {
        return drop(entity, stack, false, thrownFromHand);
    }

    /** {@code LivingEntity#drop(ItemStack, boolean randomly, boolean thrownFromHand)}. */
    public static @Nullable ItemEntity drop(LivingEntity entity, ItemStack stack, boolean randomly, boolean thrownFromHand) {
        if (stack.isEmpty()) {
            return null;
        }
        if (entity.level().isClientSide()) {
            swing(entity, InteractionHand.MAIN_HAND);
            return null;
        }
        ItemEntity item = entity.createItemStackToDrop(stack, randomly, thrownFromHand);
        if (item != null) {
            entity.level().addFreshEntity(item);
        }
        return item;
    }
}
