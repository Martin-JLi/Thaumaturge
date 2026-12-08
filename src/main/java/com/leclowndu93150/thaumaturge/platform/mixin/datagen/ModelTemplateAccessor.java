package com.leclowndu93150.thaumaturge.platform.mixin.datagen;

import java.util.Optional;
import java.util.Set;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Replaces NeoForge's access transformer on {@link ModelTemplate}'s fields (used by {@code ExtendedModelTemplateBuilder.of}). */
@Mixin(ModelTemplate.class)
public interface ModelTemplateAccessor {
    @Accessor("model")
    Optional<Identifier> thaumaturge$getModel();

    @Accessor("suffix")
    Optional<String> thaumaturge$getSuffix();

    @Accessor("requiredSlots")
    Set<TextureSlot> thaumaturge$getRequiredSlots();
}
