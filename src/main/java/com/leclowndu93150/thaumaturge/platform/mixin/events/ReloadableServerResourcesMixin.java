package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.events.GameEventBridge;
import net.minecraft.server.ReloadableServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableServerResources.class)
abstract class ReloadableServerResourcesMixin {
    /** Records the resources whose tags are being bound; see GameEventBridge (TagsUpdatedEvent.ServerDataLoad). */
    @Inject(method = "updateComponentsAndStaticRegistryTags", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", ordinal = 1))
    private void thaumaturge$tagsUpdated(CallbackInfo ci) {
        // The RegistryAccess is only available through Fabric's TAGS_LOADED callback, fired at the end of this method.
        GameEventBridge.pendingServerResources = (ReloadableServerResources) (Object) this;
    }
}
