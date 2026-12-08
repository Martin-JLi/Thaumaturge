package com.leclowndu93150.thaumaturge.platform.mixin.events;

import com.leclowndu93150.thaumaturge.platform.fml.ModLoader;
import com.leclowndu93150.thaumaturge.platform.neoforge.event.AddPackFindersEvent;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires AddPackFindersEvent for every pack repository built around a vanilla built-in source (client resources and
 * server data). NeoForge fires it from ResourcePackLoader at the same construction points.
 */
@Mixin(PackRepository.class)
abstract class PackRepositoryMixin {
    @Shadow
    @Final
    @Mutable
    public Set<RepositorySource> sources;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void thaumaturge$addPackFinders(RepositorySource[] providers, CallbackInfo ci) {
        PackType type = null;
        boolean hasFolder = false;
        for (RepositorySource source : this.sources) {
            if (source instanceof BuiltInPackSource builtIn) {
                type = ((BuiltInPackSourceAccessor) builtIn).thaumaturge$getPackType();
            } else if (source instanceof FolderRepositorySource) {
                hasFolder = true;
            }
        }
        if (type == null) {
            return;
        }
        Set<RepositorySource> mutable = new LinkedHashSet<>(this.sources);
        // NeoForge marks only the vanilla-only server repository as trusted
        ModLoader.postEvent(new AddPackFindersEvent(type, mutable::add, type == PackType.SERVER_DATA && !hasFolder));
        this.sources = mutable;
    }
}
