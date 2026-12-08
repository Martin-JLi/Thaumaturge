package com.leclowndu93150.thaumaturge.platform.neoforge.event;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.util.BlockSnapshot;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.EntityMobGriefingEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.ProjectileImpactEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.item.ItemExpireEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.FinalizeSpawnEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingConversionEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingDestroyBlockEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingEntityUseItemEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingExperienceDropEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.MobEffectEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.ItemEntityPickupEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.ItemTooltipEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.PlayerEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.PlayerWakeUpEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.BlockEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.ChunkTicketLevelUpdatedEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.ChunkWatchEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.ExplosionEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.EntityTickEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.LevelTickEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.PlayerTickEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.ServerTickEvent;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/** Subset of NeoForge's {@code EventHooks} used by Thaumaturge and by the event mixins. */
public final class EventHooks {
    private EventHooks() {}

    public static boolean onBlockPlace(@Nullable Entity entity, BlockSnapshot blockSnapshot, Direction direction) {
        BlockState placedAgainst = blockSnapshot.getLevel().getBlockState(blockSnapshot.getPos().relative(direction.getOpposite()));
        return NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(blockSnapshot, placedAgainst, entity)).isCanceled();
    }

    public static boolean doPlayerHarvestCheck(Player player, BlockState state, BlockGetter level, BlockPos pos) {
        boolean vanillaValue = player.hasCorrectToolForDrops(state);
        return NeoForge.EVENT_BUS.post(new PlayerEvent.HarvestCheck(player, state, level, pos, vanillaValue)).canHarvest();
    }

    public static float getBreakSpeed(Player player, BlockState state, float original, @Nullable BlockPos pos) {
        PlayerEvent.BreakSpeed event = NeoForge.EVENT_BUS.post(new PlayerEvent.BreakSpeed(player, state, original, pos));
        return event.isCanceled() ? -1 : event.getNewSpeed();
    }

    /**
     * Fires {@link FinalizeSpawnEvent} and, unless cancelled, calls {@link Mob#finalizeSpawn}.
     */
    @Nullable
    @SuppressWarnings("deprecation")
    public static SpawnGroupData finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData) {
        var event = NeoForge.EVENT_BUS.post(new FinalizeSpawnEvent(mob, level, mob.getX(), mob.getY(), mob.getZ(), difficulty, spawnType, spawnData, null));
        if (!event.isCanceled()) {
            return mob.finalizeSpawn(level, event.getDifficulty(), event.getSpawnType(), event.getSpawnData());
        }
        return null;
    }

    public static int getExperienceDrop(LivingEntity entity, @Nullable Player attackingPlayer, int originalExperience) {
        LivingExperienceDropEvent event = NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(entity, attackingPlayer, originalExperience));
        return event.isCanceled() ? 0 : event.getDroppedExperience();
    }

    public static ItemTooltipEvent onItemTooltip(ItemStack itemStack, @Nullable Player entityPlayer, List<Component> list, TooltipFlag flags, Item.TooltipContext context, TooltipDisplay display) {
        return NeoForge.EVENT_BUS.post(new ItemTooltipEvent(itemStack, entityPlayer, list, flags, context, display));
    }

    public static ItemStack onItemUseFinish(LivingEntity entity, ItemStack item, int duration, ItemStack result) {
        return NeoForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Finish(entity, item, duration, result)).getResultStack();
    }

    public static int onItemExpire(ItemEntity entity) {
        return NeoForge.EVENT_BUS.post(new ItemExpireEvent(entity)).getExtraLife();
    }

    public static ItemEntityPickupEvent.Pre fireItemPickupPre(ItemEntity itemEntity, Player player) {
        return NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Pre(player, itemEntity));
    }

    public static void fireItemPickupPost(ItemEntity itemEntity, Player player, ItemStack copy) {
        NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Post(player, itemEntity, copy));
    }

    public static void onPlayerWakeup(Player player, boolean wakeImmediately, boolean updateLevel) {
        NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(player, wakeImmediately, updateLevel));
    }

    public static void onPlayerClone(Player player, Player oldPlayer, boolean wasDeath) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.Clone(player, oldPlayer, wasDeath));
    }

    public static boolean onExplosionStart(Level level, ServerExplosion explosion) {
        return NeoForge.EVENT_BUS.post(new ExplosionEvent.Start(level, explosion)).isCanceled();
    }

    public static void onExplosionDetonate(Level level, ServerExplosion explosion, List<Entity> entities, List<BlockPos> blocks) {
        NeoForge.EVENT_BUS.post(new ExplosionEvent.Detonate(level, explosion, entities, blocks));
    }

    public static boolean onProjectileImpact(Projectile projectile, HitResult ray) {
        return NeoForge.EVENT_BUS.post(new ProjectileImpactEvent(projectile, ray)).isCanceled();
    }

    public static boolean onEntityDestroyBlock(LivingEntity entity, BlockPos pos, BlockState state) {
        return !NeoForge.EVENT_BUS.post(new LivingDestroyBlockEvent(entity, pos, state)).isCanceled();
    }

    /**
     * Checks if an entity can perform a griefing action. Fires {@link EntityMobGriefingEvent} when an entity is given.
     */
    public static boolean canEntityGrief(ServerLevel level, @Nullable Entity entity) {
        if (entity == null) {
            return level.getGameRules().get(GameRules.MOB_GRIEFING);
        }
        return NeoForge.EVENT_BUS.post(new EntityMobGriefingEvent(level, entity)).canGrief();
    }

    public static void fireChunkTicketLevelUpdated(ServerLevel level, long chunkPos, int oldTicketLevel, int newTicketLevel, @Nullable ChunkHolder chunkHolder) {
        if (oldTicketLevel != newTicketLevel) {
            NeoForge.EVENT_BUS.post(new ChunkTicketLevelUpdatedEvent(level, chunkPos, oldTicketLevel, newTicketLevel, chunkHolder));
        }
    }

    public static void fireChunkSent(ServerPlayer entity, LevelChunk chunk, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new ChunkWatchEvent.Sent(entity, chunk, level));
    }

    public static boolean canLivingConvert(LivingEntity entity, EntityType<? extends LivingEntity> outcome, Consumer<Integer> timer) {
        return !NeoForge.EVENT_BUS.post(new LivingConversionEvent.Pre(entity, outcome, timer)).isCanceled();
    }

    public static void firePlayerChangedDimensionEvent(Player player, ResourceKey<Level> fromDim, ResourceKey<Level> toDim) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerChangedDimensionEvent(player, fromDim, toDim));
    }

    public static void firePlayerLoggedIn(Player player) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
    }

    public static void firePlayerLoggedOut(Player player) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(player));
    }

    public static void firePlayerRespawnEvent(ServerPlayer player, boolean fromEndFight) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerRespawnEvent(player, fromEndFight));
    }

    public static void firePlayerCraftingEvent(Player player, ItemStack crafted, Container craftMatrix) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.ItemCraftedEvent(player, crafted, craftMatrix));
    }

    public static EntityTickEvent.Pre fireEntityTickPre(Entity entity) {
        return NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity));
    }

    public static void fireEntityTickPost(Entity entity) {
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
    }

    public static void firePlayerTickPre(Player player) {
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Pre(player));
    }

    public static void firePlayerTickPost(Player player) {
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
    }

    public static void fireLevelTickPre(Level level, BooleanSupplier haveTime) {
        NeoForge.EVENT_BUS.post(new LevelTickEvent.Pre(haveTime, level));
    }

    public static void fireLevelTickPost(Level level, BooleanSupplier haveTime) {
        NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(haveTime, level));
    }

    public static void fireServerTickPre(BooleanSupplier haveTime, MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(haveTime, server));
    }

    public static void fireServerTickPost(BooleanSupplier haveTime, MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(haveTime, server));
    }

    public static com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.BonemealEvent fireBonemealEvent(@Nullable Player player, Level level, BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source, ItemStack stack) {
        return NeoForge.EVENT_BUS.post(new com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.player.BonemealEvent(player, level, pos, state, source, stack));
    }

    /**
     * NeoForge's {@code BoneMealItem.applyBonemeal(ItemStack, Level, BlockPos, Player)}: fires BonemealEvent, then applies
     * vanilla bone meal logic. Vanilla bone meal use and {@code BoneMealItem.growCrop} are routed here by a mixin.
     */
    public static boolean applyBonemeal(ItemStack itemStack, Level level, BlockPos pos, @Nullable Player player) {
        BlockState state = level.getBlockState(pos);
        var event = fireBonemealEvent(player, level, pos, state, net.minecraft.world.level.block.BonemealSource.INTERACTION, itemStack);
        if (event.isCanceled()) {
            return event.isSuccessful();
        }
        if (state.getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock block
                && block.isValidBonemealTarget(level, pos, state, net.minecraft.world.level.block.BonemealSource.INTERACTION)) {
            if (level instanceof ServerLevel serverLevel) {
                if (block.isBonemealSuccess(level, level.getRandom(), pos, state, net.minecraft.world.level.block.BonemealSource.INTERACTION)) {
                    block.performBonemeal(serverLevel, level.getRandom(), pos, state, net.minecraft.world.level.block.BonemealSource.INTERACTION);
                }
                itemStack.shrink(1);
            }
            return true;
        }
        return false;
    }

    public static boolean onEffectRemoved(LivingEntity entity, Holder<MobEffect> effect) {
        return NeoForge.EVENT_BUS.post(new MobEffectEvent.Remove(entity, effect)).isCanceled();
    }

    public static boolean onEffectRemoved(LivingEntity entity, MobEffectInstance effectInstance) {
        return NeoForge.EVENT_BUS.post(new MobEffectEvent.Remove(entity, effectInstance)).isCanceled();
    }
}
