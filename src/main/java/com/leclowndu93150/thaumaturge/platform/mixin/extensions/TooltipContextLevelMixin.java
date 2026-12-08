package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.ITooltipContextExtension;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** The anonymous context created by {@code Item.TooltipContext.of(Level)}. */
@Mixin(targets = "net.minecraft.world.item.Item$TooltipContext$2")
public abstract class TooltipContextLevelMixin implements ITooltipContextExtension {
    @Shadow
    @Final
    Level val$level;

    @Override
    public Level level() {
        return this.val$level;
    }
}
