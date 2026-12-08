package com.leclowndu93150.thaumaturge.platform.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;

/** Subset of NeoForge's {@code IItemStackExtension}, injected into {@link ItemStack}. */
public interface IItemStackExtension {
    private ItemStack self() {
        return (ItemStack) this;
    }

    /** Overridden by {@code ItemStackMixin} (adventure-mode check, stats, after-use component effects). */
    default InteractionResult onItemUseFirst(UseOnContext context) {
        return self().getItem().onItemUseFirst(self(), context);
    }

    default int getEntityLifespan(Level level) {
        return self().getItem().getEntityLifespan(self(), level);
    }

    default boolean doesSneakBypassUse(LevelReader level, BlockPos pos, Player player) {
        return self().isEmpty() || self().getItem().doesSneakBypassUse(self(), level, pos, player);
    }

    default boolean canWalkOnPowderedSnow(LivingEntity wearer) {
        return self().getItem().canWalkOnPowderedSnow(self(), wearer);
    }

    /** NeoForge patch method: {@return whether the component patch of this stack is empty} */
    default boolean isComponentsPatchEmpty() {
        return self().isEmpty() || self().getComponentsPatch().isEmpty();
    }
}
