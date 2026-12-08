package com.leclowndu93150.thaumaturge.platform.mixin.common;

import com.leclowndu93150.thaumaturge.platform.neoforge.common.loot.LootModifierManager;
import com.leclowndu93150.thaumaturge.platform.neoforge.registries.datamaps.DataMapLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.ReloadableServerRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge applies data maps right after the reloaded tags are bound (TagsUpdatedEvent.ServerDataLoad). Here they are
 * applied (with global loot modifiers) at the end of the same method, once default components are bound too.
 */
@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin {
    @Shadow
    @Final
    private ReloadableServerRegistries.Holder fullRegistryHolder;

    @Inject(method = "updateComponentsAndStaticRegistryTags", at = @At("TAIL"))
    private void thaumaturge$applyDataMaps(CallbackInfo ci) {
        HolderLookup.Provider registries = fullRegistryHolder.lookup();
        LootModifierManager.applyPending(registries);
        if (registries instanceof RegistryAccess access) {
            DataMapLoader.applyPending(access);
        }
    }
}
