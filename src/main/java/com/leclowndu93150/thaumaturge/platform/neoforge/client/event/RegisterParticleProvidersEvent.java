package com.leclowndu93150.thaumaturge.platform.neoforge.client.event;

import com.leclowndu93150.thaumaturge.platform.bus.api.Event;
import com.leclowndu93150.thaumaturge.platform.fml.event.IModBusEvent;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import org.jetbrains.annotations.ApiStatus;

/**
 * Fired for registering particle providers. Fired once on the mod bus during client initialization; providers are
 * forwarded to Fabric's {@link ParticleProviderRegistry}.
 */
public class RegisterParticleProvidersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterParticleProvidersEvent() {}

    /** Registers a provider for a particle type that does not use a sprite set from a particle definition JSON. */
    public <T extends ParticleOptions> void registerSpecial(ParticleType<T> type, ParticleProvider<T> provider) {
        ParticleProviderRegistry.getInstance().register(type, provider);
    }

    /** Registers a provider for a particle type whose sprites come from its particle definition JSON. */
    public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type, SpriteParticleRegistration<T> registration) {
        ParticleProviderRegistry.getInstance().register(type, registration::create);
    }

    /** Replacement for vanilla's private {@code ParticleResources.SpriteParticleRegistration}. */
    @FunctionalInterface
    public interface SpriteParticleRegistration<T extends ParticleOptions> {
        ParticleProvider<T> create(SpriteSet spriteSet);
    }
}
