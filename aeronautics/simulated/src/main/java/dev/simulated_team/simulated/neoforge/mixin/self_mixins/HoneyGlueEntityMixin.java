package dev.simulated_team.simulated.neoforge.mixin.self_mixins;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import dev.ryanhcode.sable.compat.TagIO;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(HoneyGlueEntity.class)
public abstract class HoneyGlueEntityMixin implements IEntityWithComplexSpawn {

    @Shadow
    public abstract void addAdditionalSaveData(ValueOutput output);

    @Shadow
    public abstract void readAdditionalSaveData(ValueInput input);

    @Override
    public void writeSpawnData(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        registryFriendlyByteBuf.writeNbt(TagIO.collect(registryFriendlyByteBuf.registryAccess(), this::addAdditionalSaveData));
    }

    @Override
    public void readSpawnData(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        this.readAdditionalSaveData(TagIO.input(registryFriendlyByteBuf.registryAccess(), registryFriendlyByteBuf.readNbt()));
    }
    
}
