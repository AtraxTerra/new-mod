package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.BehaviourType;
import dev.simulated_team.simulated.api.tooltip.AudioTicker;
import org.jetbrains.annotations.Nullable;

/**
 * Plays the sounds of kinetic blocks, and those a block entity has on top
 */
public class BlockEntityAudioBehaviour<T extends SmartBlockEntity> extends BlockEntityBehaviour<T> {
    public static final BehaviourType<BlockEntityAudioBehaviour<?>> TYPE = new BehaviourType<>();

    @Nullable
    private final KineticAudioBehaviour<?> kinetic;

    public BlockEntityAudioBehaviour(final T blockEntity) {
        super(blockEntity);
        this.kinetic = blockEntity instanceof final KineticBlockEntity kineticBlockEntity ? new KineticAudioBehaviour<>(kineticBlockEntity) : null;
    }

    @Override
    public void tick() {
        if (this.kinetic != null) {
            this.kinetic.tickAudio();
        }

        if (this.blockEntity instanceof final AudioTicker ticker) {
            ticker.tickAudio();
        }
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }
}
