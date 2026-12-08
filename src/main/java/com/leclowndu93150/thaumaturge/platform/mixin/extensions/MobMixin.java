package com.leclowndu93150.thaumaturge.platform.mixin.extensions;

import com.leclowndu93150.thaumaturge.platform.extensions.IMobExtension;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Mob.class)
public abstract class MobMixin implements IMobExtension {
    @Unique
    private boolean thaumaturge$spawnCancelled;

    @Override
    public boolean isSpawnCancelled() {
        return this.thaumaturge$spawnCancelled;
    }

    @Override
    public void setSpawnCancelled(boolean cancel) {
        if (((Mob) (Object) this).isAddedToLevel()) {
            throw new UnsupportedOperationException("Late invocations of Mob#setSpawnCancelled are not permitted.");
        }
        this.thaumaturge$spawnCancelled = cancel;
    }
}
