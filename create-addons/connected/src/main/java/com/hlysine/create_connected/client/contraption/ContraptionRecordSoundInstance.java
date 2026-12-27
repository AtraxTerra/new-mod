package com.hlysine.create_connected.client.contraption;

import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;

public class ContraptionRecordSoundInstance extends AbstractTickableSoundInstance {
    private final WeakReference<AbstractContraptionEntity> contraptionEntity;
    private final BlockPos contraptionPos;

    public ContraptionRecordSoundInstance(SoundEvent sound, AbstractContraptionEntity contraptionEntity, BlockPos contraptionPos) {
        super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        // like the ones in the world
        this.volume = 4.0F;
        this.pitch = 1.0F;
        this.looping = false;
        this.delay = 0;
        this.attenuation = Attenuation.LINEAR;
        this.contraptionEntity = new WeakReference<>(contraptionEntity);
        this.contraptionPos = contraptionPos;
        tick();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        AbstractContraptionEntity entity = contraptionEntity.get();
        if (entity == null || entity.isRemoved()) {
            stop();
            return;
        }
        Vec3 vec = entity.toGlobalVector(Vec3.atCenterOf(contraptionPos), 1);
        this.x = vec.x;
        this.y = vec.y;
        this.z = vec.z;
    }
}
