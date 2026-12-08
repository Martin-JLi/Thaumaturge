package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.internal.ModelLoadingHooks;
import java.lang.reflect.Type;
import net.minecraft.client.resources.model.UnbakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds NeoForge's {@code "loader"} key to Fabric's model JSON deserializer (which only knows {@code "fabric:type"}),
 * dispatching to loaders registered in {@code ModelEvent.RegisterLoaders}.
 */
@Mixin(targets = "net.fabricmc.fabric.impl.client.model.loading.UnbakedModelJsonDeserializer", remap = false)
abstract class UnbakedModelJsonDeserializerMixin {
    @Inject(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/resources/model/UnbakedModel;", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$neoForgeLoader(JsonElement json, Type type, JsonDeserializationContext context, CallbackInfoReturnable<UnbakedModel> cir) {
        UnbakedModel model = ModelLoadingHooks.tryLoad(json, context);
        if (model != null) {
            cir.setReturnValue(model);
        }
    }
}
