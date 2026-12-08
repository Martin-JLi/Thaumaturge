package com.leclowndu93150.thaumaturge.platform.neoforge.client;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import org.jetbrains.annotations.ApiStatus;

/** Subset of NeoForge's {@code ClientHooks} used by the client API classes of this layer. */
@ApiStatus.Internal
public final class ClientHooks {
    private ClientHooks() {}

    /** Forwards to Fabric's {@link ModelLayerRegistry}, which feeds {@code LayerDefinitions.createRoots}. */
    public static void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
        ModelLayerRegistry.registerModelLayer(layerLocation, supplier::get);
    }

    public static void copyModelProperties(HumanoidModel<?> original, HumanoidModel<?> replacement) {
        copyModelPartProperties(original.head, replacement.head);
        copyModelPartProperties(original.hat, replacement.hat);
        copyModelPartProperties(original.body, replacement.body);
        copyModelPartProperties(original.rightArm, replacement.rightArm);
        copyModelPartProperties(original.leftArm, replacement.leftArm);
        copyModelPartProperties(original.rightLeg, replacement.rightLeg);
        copyModelPartProperties(original.leftLeg, replacement.leftLeg);
    }

    private static void copyModelPartProperties(ModelPart original, ModelPart replacement) {
        replacement.visible = original.visible;
        replacement.x = original.x;
        replacement.y = original.y;
        replacement.z = original.z;
        replacement.xRot = original.xRot;
        replacement.yRot = original.yRot;
        replacement.zRot = original.zRot;
        replacement.xScale = original.xScale;
        replacement.yScale = original.yScale;
        replacement.zScale = original.zScale;
    }
}
