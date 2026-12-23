package dev.simulated_team.simulated.content.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Particle options that know how to create and register their own type
 */
public interface ICustomParticleData<T extends ParticleOptions> {

    MapCodec<T> getCodec(ParticleType<T> type);

    StreamCodec<? super RegistryFriendlyByteBuf, T> getStreamCodec();

    default ParticleType<T> createType() {
        return new ParticleType<>(false) {
            @Override
            public MapCodec<T> codec() {
                return ICustomParticleData.this.getCodec(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return ICustomParticleData.this.getStreamCodec();
            }
        };
    }

    /**
     * Client only
     */
    void register(ParticleType<T> type, RegisterParticleProvidersEvent event);
}
