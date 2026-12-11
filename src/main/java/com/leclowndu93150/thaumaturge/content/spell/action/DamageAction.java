package com.leclowndu93150.thaumaturge.content.spell.action;

import com.leclowndu93150.thaumaturge.api.spell.affinity.ActionContext;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellAction;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellActionType;
import com.leclowndu93150.thaumaturge.registry.TTSpellActions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public record DamageAction(ResourceKey<DamageType> damageType, float base, float perPower, float undeadMultiplier, boolean waterSensitiveOnly) implements SpellAction {
    public static final MapCodec<DamageAction> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(ResourceKey.codec(Registries.DAMAGE_TYPE).fieldOf("damage_type").forGetter(DamageAction::damageType), Codec.FLOAT.optionalFieldOf("base", 0.0F).forGetter(DamageAction::base),
                    Codec.FLOAT.optionalFieldOf("per_power", 1.0F).forGetter(DamageAction::perPower), Codec.FLOAT.optionalFieldOf("undead_multiplier", 1.0F).forGetter(DamageAction::undeadMultiplier),
                    Codec.BOOL.optionalFieldOf("water_sensitive_only", false).forGetter(DamageAction::waterSensitiveOnly)).apply(i, DamageAction::new));

    /** Multiplier on damage from spells cast by players; boss and mob spells are unaffected. */
    public static final float PLAYER_SPELL_DAMAGE_MULTIPLIER = 4.0F;

    public static float playerMultiplier(Entity caster) {
        return caster instanceof Player ? PLAYER_SPELL_DAMAGE_MULTIPLIER : 1.0F;
    }

    @Override
    public SpellActionType<?> type() {
        return TTSpellActions.DAMAGE.get();
    }

    @Override
    public void apply(ActionContext ctx) {
        Entity entity = ActionTargets.entity(ctx).orElse(null);
        if (entity == null) {
            return;
        }
        boolean undead = entity.is(EntityTypeTags.UNDEAD);
        if (waterSensitiveOnly && !(entity instanceof LivingEntity living && living.isSensitiveToWater())) {
            return;
        }
        float amount = ActionTargets.magnitude(base, perPower, ctx) * (undead ? undeadMultiplier : 1.0F) * playerMultiplier(ctx.cast().caster());
        if (amount > 0.0F) {
            entity.hurtServer(ctx.cast().level(), ctx.cast().level().damageSources().source(damageType, ctx.cast().caster()), amount);
        }
    }
}
