package com.leclowndu93150.thaumaturge.client.model.connected;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterBlockStateModels;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class ConnectedModelRegistration {
    private ConnectedModelRegistration() {}

    @SubscribeEvent
    public static void onRegisterBlockStateModels(RegisterBlockStateModels event) {
        event.registerModel(ConnectedSheetModel.TYPE, ConnectedSheetModel.CODEC);
        event.registerModel(ConnectedCornersModel.TYPE, ConnectedCornersModel.CODEC);
        event.registerModel(ConnectedStairsModel.TYPE, ConnectedStairsModel.CODEC);
    }
}
