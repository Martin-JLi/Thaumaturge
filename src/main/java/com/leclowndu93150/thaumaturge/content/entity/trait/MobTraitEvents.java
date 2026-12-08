package com.leclowndu93150.thaumaturge.content.entity.trait;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.world.entity.LivingEntity;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.EntityJoinLevelEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = TTIds.MODID)
public final class MobTraitEvents {
    private MobTraitEvents() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof LivingEntity living && MobTraitEngine.traits(living).size() > 0) {
            MobTraitEngine.refresh(living);
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity living && living.isAlive() && !living.level().isClientSide()) {
            MobTraitEngine.traits(living).forEach(trait -> trait.value().tick(living));
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        MobTraitDamagePipeline.apply(event);
    }
}
