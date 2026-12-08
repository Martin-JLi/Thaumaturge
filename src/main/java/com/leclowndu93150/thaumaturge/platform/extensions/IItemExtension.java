package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

/**
 * Subset of NeoForge's {@code IItemExtension}, injected into {@link net.minecraft.world.item.Item}.
 * Every hook here is wired to its vanilla call site by a mixin in {@code platform.mixin.extensions}.
 */
public interface IItemExtension {
    /** Called before the targeted block is used; anything but PASS short-circuits block and item use. */
    default InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return InteractionResult.PASS;
    }

    /** Called when the player attacks an entity with this item; return true to cancel the attack. */
    default boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return false;
    }

    /** The lifespan in ticks of an {@link net.minecraft.world.entity.item.ItemEntity} holding this item. */
    default int getEntityLifespan(ItemStack itemStack, Level level) {
        return 6000;
    }

    /** Whether sneaking with this item still allows the targeted block to be used. */
    default boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return false;
    }

    /** Whether the first-person re-equip animation plays when the held stack changes. */
    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack != newStack;
    }

    /** Whether boots of this item let the wearer walk on powder snow. */
    default boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
        return stack.is(Items.LEATHER_BOOTS);
    }
}
