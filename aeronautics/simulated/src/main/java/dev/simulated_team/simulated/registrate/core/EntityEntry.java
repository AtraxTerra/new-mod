package dev.simulated_team.simulated.registrate.core;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class EntityEntry<T extends Entity> extends RegistryEntry<EntityType<?>, EntityType<T>> {

    public EntityEntry(final ResourceKey<EntityType<?>> key) {
        super(key);
    }

    @Nullable
    public T create(final Level level) {
        return this.get().create(level, EntitySpawnReason.LOAD);
    }

    public boolean is(@Nullable final Entity entity) {
        return entity != null && entity.getType() == this.get();
    }
}
