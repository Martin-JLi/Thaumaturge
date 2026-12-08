package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IItemStackExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements IItemStackExtension {
    @Shadow
    public abstract boolean canPlaceOnBlockInAdventureMode(BlockInWorld blockInWorld);

    @Shadow
    public abstract Item getItem();

    @Shadow
    public abstract ItemStack copy();

    @Shadow
    protected abstract ItemStack applyAfterUseComponentSideEffects(LivingEntity user, ItemStack stackBeforeUsing);

    /**
     * Mirrors NeoForge's ItemStack patch ({@code onItemUse} shared with {@code useOn}). The
     * {@code UseItemOnBlockEvent(ITEM_BEFORE_BLOCK)} NeoForge posts first belongs to the events layer and is not fired here.
     */
    @Override
    public InteractionResult onItemUseFirst(UseOnContext context) {
        ItemStack self = (ItemStack) (Object) this;
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player != null && !player.getAbilities().mayBuild && !this.canPlaceOnBlockInAdventureMode(new BlockInWorld(context.getLevel(), pos, false))) {
            return InteractionResult.PASS;
        }
        ItemStack stackBeforeUse = this.copy();
        Item usedItem = this.getItem();
        InteractionResult result = usedItem.onItemUseFirst(self, context);
        if (player != null && result instanceof InteractionResult.Success success && success.wasItemInteraction()) {
            player.awardStat(Stats.ITEM_USED.get(usedItem));
            ItemStack transformTo = success.heldItemTransformedTo() == null ? self : success.heldItemTransformedTo();
            ItemStack resultStack = ((ItemStackMixin) (Object) transformTo).applyAfterUseComponentSideEffects(player, stackBeforeUse);
            return success.heldItemTransformedTo(resultStack);
        }
        return result;
    }
}
