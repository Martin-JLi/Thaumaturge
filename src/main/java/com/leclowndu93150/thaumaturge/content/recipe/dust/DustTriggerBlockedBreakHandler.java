package com.leclowndu93150.thaumaturge.content.recipe.dust;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.level.block.BreakBlockEvent;

@EventBusSubscriber(modid = TTIds.MODID)
public final class DustTriggerBlockedBreakHandler {
    @SubscribeEvent
    public static void vetoSwapPendingBreak(BreakBlockEvent event) {
        if (!DustTriggerSwapQueue.isBlocked(event.getLevel(), event.getPos())) {
            return;
        }
        event.setNotifyClient(true);
        event.setCanceled(true);
    }
}
