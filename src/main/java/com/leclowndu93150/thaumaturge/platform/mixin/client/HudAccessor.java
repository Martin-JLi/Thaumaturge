package com.leclowndu93150.thaumaturge.platform.mixin.client;

import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Hud.class)
public interface HudAccessor {
    @Accessor("SPYGLASS_SCOPE_LOCATION")
    static Identifier thaumaturge$getSpyglassScopeLocation() {
        throw new AssertionError();
    }
}
