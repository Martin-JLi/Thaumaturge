package com.leclowndu93150.thaumaturge.data.tag;

import com.leclowndu93150.thaumaturge.registry.TTEffectTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

public final class TTMobEffectTagsProvider extends TagsProvider<MobEffect> {
    public TTMobEffectTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.MOB_EFFECT, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookupProvider) {
        tag(TTEffectTags.MANA_BEAN_EFFECTS).add(MobEffects.SPEED.unwrapKey().orElseThrow()).add(MobEffects.SLOWNESS.unwrapKey().orElseThrow()).add(MobEffects.HASTE.unwrapKey().orElseThrow())
                .add(MobEffects.MINING_FATIGUE.unwrapKey().orElseThrow()).add(MobEffects.STRENGTH.unwrapKey().orElseThrow()).add(MobEffects.INSTANT_HEALTH.unwrapKey().orElseThrow())
                .add(MobEffects.INSTANT_DAMAGE.unwrapKey().orElseThrow()).add(MobEffects.JUMP_BOOST.unwrapKey().orElseThrow()).add(MobEffects.NAUSEA.unwrapKey().orElseThrow())
                .add(MobEffects.REGENERATION.unwrapKey().orElseThrow()).add(MobEffects.RESISTANCE.unwrapKey().orElseThrow()).add(MobEffects.FIRE_RESISTANCE.unwrapKey().orElseThrow())
                .add(MobEffects.WATER_BREATHING.unwrapKey().orElseThrow()).add(MobEffects.INVISIBILITY.unwrapKey().orElseThrow()).add(MobEffects.BLINDNESS.unwrapKey().orElseThrow())
                .add(MobEffects.NIGHT_VISION.unwrapKey().orElseThrow()).add(MobEffects.HUNGER.unwrapKey().orElseThrow()).add(MobEffects.WEAKNESS.unwrapKey().orElseThrow())
                .add(MobEffects.POISON.unwrapKey().orElseThrow()).add(MobEffects.WITHER.unwrapKey().orElseThrow()).add(MobEffects.HEALTH_BOOST.unwrapKey().orElseThrow())
                .add(MobEffects.ABSORPTION.unwrapKey().orElseThrow()).add(MobEffects.SATURATION.unwrapKey().orElseThrow());
    }
}
