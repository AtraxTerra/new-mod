package com.ldtteam.common.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Entities to and from plain tags.
 */
public final class EntityIO
{
    private EntityIO()
    {
    }

    public static Optional<EntityType<?>> type(final HolderLookup.Provider provider, final CompoundTag tag)
    {
        return EntityType.by(TagIO.input(provider, tag));
    }

    public static <T extends Entity> @Nullable T create(final EntityType<T> type, final Level level)
    {
        return type.create(level, EntitySpawnReason.LOAD);
    }

    public static void load(final Entity entity, final CompoundTag tag)
    {
        entity.load(TagIO.input(entity.registryAccess(), tag));
    }

    /**
     * Adds the entity with its type id to the tag.
     *
     * @return false if the entity must not be saved
     */
    public static boolean save(final Entity entity, final CompoundTag tag)
    {
        final boolean[] saved = new boolean[1];
        tag.merge(TagIO.collect(entity.registryAccess(), output -> saved[0] = entity.save(output)));
        return saved[0];
    }
}
