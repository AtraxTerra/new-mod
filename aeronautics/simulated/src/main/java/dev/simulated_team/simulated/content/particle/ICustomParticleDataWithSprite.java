package dev.simulated_team.simulated.content.particle;

import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public interface ICustomParticleDataWithSprite<T extends ParticleOptions> extends ICustomParticleData<T> {

    /**
     * Client only
     */
    ParticleResources.SpriteParticleRegistration<T> getMetaFactory();

    @Override
    default void register(final ParticleType<T> type, final RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(type, this.getMetaFactory());
    }
}
