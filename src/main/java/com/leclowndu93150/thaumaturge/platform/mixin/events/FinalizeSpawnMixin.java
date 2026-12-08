package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.NeoForge;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.FinalizeSpawnEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.structure.structures.OceanRuinPieces;
import net.minecraft.world.level.levelgen.structure.structures.SwampHutPiece;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * NeoForge redirects every vanilla {@code Mob#finalizeSpawn} call through {@code EventHooks.finalizeMobSpawn} with a
 * coremod. Here the call sites for natural, chunk-generation, structure, spawner, patrol and spawn-egg/command spawns
 * (via EntityType) are wrapped. Spawner special-casing (firing even when spawn data has NBT) is not replicated.
 */
@Mixin(value = {EntityType.class, NaturalSpawner.class, BaseSpawner.class, TrialSpawner.class, StructureTemplate.class, WoodlandMansionPieces.WoodlandMansionPiece.class, PatrolSpawner.class,
        OceanRuinPieces.OceanRuinPiece.class, SwampHutPiece.class}, targets = "net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces$OceanMonumentPiece")
abstract class FinalizeSpawnMixin {
    private static final String FINALIZE_DESC = "finalizeSpawn(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/SpawnGroupData;)Lnet/minecraft/world/entity/SpawnGroupData;";

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;" + FINALIZE_DESC), require = 0)
    private @Nullable SpawnGroupData thaumaturge$finalizeMob(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation<SpawnGroupData> original) {
        return thaumaturge$fire(mob, level, difficulty, reason, data, original);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/PatrollingMonster;" + FINALIZE_DESC), require = 0)
    private @Nullable SpawnGroupData thaumaturge$finalizePatrol(PatrollingMonster mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation<SpawnGroupData> original) {
        return thaumaturge$fire(mob, level, difficulty, reason, data, original);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/ElderGuardian;" + FINALIZE_DESC), require = 0)
    private @Nullable SpawnGroupData thaumaturge$finalizeElder(ElderGuardian mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation<SpawnGroupData> original) {
        return thaumaturge$fire(mob, level, difficulty, reason, data, original);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/zombie/Drowned;" + FINALIZE_DESC), require = 0)
    private @Nullable SpawnGroupData thaumaturge$finalizeDrowned(Drowned mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation<SpawnGroupData> original) {
        return thaumaturge$fire(mob, level, difficulty, reason, data, original);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Witch;" + FINALIZE_DESC), require = 0)
    private @Nullable SpawnGroupData thaumaturge$finalizeWitch(Witch mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation<SpawnGroupData> original) {
        return thaumaturge$fire(mob, level, difficulty, reason, data, original);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/feline/Cat;" + FINALIZE_DESC), require = 0)
    private @Nullable SpawnGroupData thaumaturge$finalizeCat(Cat mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation<SpawnGroupData> original) {
        return thaumaturge$fire(mob, level, difficulty, reason, data, original);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static @Nullable SpawnGroupData thaumaturge$fire(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data, Operation original) {
        var event = NeoForge.EVENT_BUS.post(new FinalizeSpawnEvent(mob, level, mob.getX(), mob.getY(), mob.getZ(), difficulty, reason, data, null));
        if (event.isCanceled()) {
            return null;
        }
        return (SpawnGroupData) original.call(mob, level, event.getDifficulty(), event.getSpawnType(), event.getSpawnData());
    }
}
