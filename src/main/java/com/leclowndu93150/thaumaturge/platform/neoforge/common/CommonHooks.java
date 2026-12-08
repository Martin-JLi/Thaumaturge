package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import com.google.common.base.Preconditions;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.damagesource.DamageContainer;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.ItemAttributeModifierEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingDamageEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingDeathEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingDropsEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingFallEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingShieldBlockEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.AttackEntityEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.PlayerInteractEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.BlockDropsEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.block.BreakBlockEvent;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Subset of NeoForge's {@code CommonHooks} used by Thaumaturge and by the event mixins. */
public final class CommonHooks {
    private CommonHooks() {}

    public static boolean onEntityIncomingDamage(LivingEntity entity, DamageContainer container) {
        Preconditions.checkArgument(!entity.isDeadOrDying(), "The LivingIncomingDamageEvent cannot be fired with a dead entity.");
        var event = NeoForge.EVENT_BUS.post(new LivingIncomingDamageEvent(entity, container));
        return event.isCanceled() || entity.isDeadOrDying();
    }

    public static float onLivingDamagePre(LivingEntity entity, DamageContainer container) {
        return NeoForge.EVENT_BUS.post(new LivingDamageEvent.Pre(entity, container)).getNewDamage();
    }

    public static void onLivingDamagePost(LivingEntity entity, DamageContainer container) {
        NeoForge.EVENT_BUS.post(new LivingDamageEvent.Post(entity, container));
    }

    public static LivingShieldBlockEvent onDamageBlock(LivingEntity blocker, DamageContainer container, float blockedDamage, boolean originalBlocked) {
        return NeoForge.EVENT_BUS.post(new LivingShieldBlockEvent(blocker, container, blockedDamage, originalBlocked));
    }

    public static boolean onLivingDeath(LivingEntity entity, DamageSource src) {
        return NeoForge.EVENT_BUS.post(new LivingDeathEvent(entity, src)).isCanceled();
    }

    public static boolean onLivingDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops, boolean recentlyHit) {
        return NeoForge.EVENT_BUS.post(new LivingDropsEvent(entity, source, drops, recentlyHit)).isCanceled();
    }

    public static LivingFallEvent onLivingFall(LivingEntity entity, double distance, float damageMultiplier) {
        return NeoForge.EVENT_BUS.post(new LivingFallEvent(entity, distance, damageMultiplier));
    }

    public static void onLivingJump(LivingEntity entity) {
        NeoForge.EVENT_BUS.post(new LivingEvent.LivingJumpEvent(entity));
    }

    public static void handleBlockDrops(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, List<ItemEntity> drops, @Nullable Entity breaker, ItemStack tool) {
        BlockDropsEvent event = NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, state, blockEntity, drops, breaker, tool));
        if (!event.isCanceled()) {
            for (ItemEntity entity : event.getDrops()) {
                level.addFreshEntity(entity);
            }
            // Always pass false for dropXp since experience is handled by the event.
            state.spawnAfterBreak(level, pos, tool, false);
            if (event.getDroppedExperience() > 0) {
                ((com.leclowndu93150.thaumaturge.platform.mixin.events.BlockInvoker) state.getBlock()).thaumaturge$popExperience(level, pos, event.getDroppedExperience());
            }
        }
    }

    /**
     * Fires {@link BreakBlockEvent}, pre-cancelling it when vanilla would refuse the break anyway.
     */
    public static BreakBlockEvent fireBlockBreak(Level level, GameType gameType, Player player, BlockPos pos, BlockState state) {
        boolean preCancelEvent = false;

        ItemStack itemstack = player.getMainHandItem();
        if (!itemstack.isEmpty() && !itemstack.canDestroyBlock(state, level, pos, player)) {
            preCancelEvent = true;
        }

        if (player.blockActionRestricted(level, pos, gameType)) {
            preCancelEvent = true;
        }

        if (state.getBlock() instanceof GameMasterBlock && !player.canUseGameMasterBlocks()) {
            preCancelEvent = true;
        }

        var event = new BreakBlockEvent(level, pos, state, player);
        event.setCanceled(preCancelEvent);
        NeoForge.EVENT_BUS.post(event);

        // If the event is canceled on the server, let the client know the block still exists
        if (event.isCanceled() && event.shouldNotifyClient() && player instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundBlockUpdatePacket(pos, state));
        }

        return event;
    }

    /** Mob-griefing / LivingDestroyBlockEvent check used before an entity destroys a block. */
    public static boolean canEntityDestroy(ServerLevel level, BlockPos pos, LivingEntity entity) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks.canEntityGrief(level, entity) && state.canEntityDestroy(level, pos, entity)
                && com.leclowndu93150.thaumaturge.platform.neoforge.event.EventHooks.onEntityDestroyBlock(entity, pos, state);
    }

    /**
     * Fires {@link AttackEntityEvent}. NeoForge additionally consults {@code IItemExtension#onLeftClickEntity}; that hook
     * is provided by the item extension layer, not here.
     */
    public static boolean onPlayerAttackTarget(Player player, Entity target) {
        return !NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, target)).isCanceled();
    }

    @Nullable
    public static InteractionResult onInteractEntity(Player player, Entity entity, InteractionHand hand, Vec3 location) {
        PlayerInteractEvent.EntityInteractSpecific specific = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteractSpecific(player, hand, entity, location));
        if (specific.isCanceled()) {
            return specific.getCancellationResult();
        }
        PlayerInteractEvent.EntityInteract evt = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, hand, entity, location));
        return evt.isCanceled() ? evt.getCancellationResult() : null;
    }

    public static PlayerInteractEvent.LeftClickBlock onLeftClickBlock(Player player, BlockPos pos, Direction face, ServerboundPlayerActionPacket.Action action) {
        return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face, PlayerInteractEvent.LeftClickBlock.Action.convert(action)));
    }

    public static PlayerInteractEvent.LeftClickBlock onClientMineHold(Player player, BlockPos pos, Direction face) {
        return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face, PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD));
    }

    public static PlayerInteractEvent.RightClickBlock onRightClickBlock(Player player, InteractionHand hand, BlockPos pos, BlockHitResult hitVec) {
        return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, pos, hitVec));
    }

    public static ItemAttributeModifiers computeModifiedAttributes(ItemStack stack, ItemAttributeModifiers defaultModifiers) {
        return NeoForge.EVENT_BUS.post(new ItemAttributeModifierEvent(stack, defaultModifiers)).build();
    }
}
