package com.leclowndu93150.thaumaturge.compat.iris;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.ModList;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class IrisCompat {
    private IrisCompat() {}

    public static boolean shaderPackInUse() {
        return ModList.get().isLoaded(TTIds.IRIS) && IrisPipelineBinding.shaderPackInUse();
    }

    public static boolean isShadowPass() {
        return ModList.get().isLoaded(TTIds.IRIS) && IrisPipelineBinding.shadowPassActive();
    }

    public static boolean isSolidHandPass() {
        return ModList.get().isLoaded(TTIds.IRIS) && IrisHandPass.isSolidHandPass();
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (!ModList.get().isLoaded(TTIds.IRIS)) {
            return;
        }
        event.enqueueWork(() -> IrisPipelineBinding.bindModPipelines());
    }
}
