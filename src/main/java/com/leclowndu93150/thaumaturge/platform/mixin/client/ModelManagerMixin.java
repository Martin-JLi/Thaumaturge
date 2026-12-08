package com.leclowndu93150.thaumaturge.platform.mixin.client;

import com.leclowndu93150.thaumaturge.platform.neoforge.client.extensions.ModelManagerExtension;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Mixin;

/** Makes the injected {@link ModelManagerExtension} ({@code getStandaloneModel}) exist at runtime. */
@Mixin(ModelManager.class)
abstract class ModelManagerMixin implements ModelManagerExtension {}
