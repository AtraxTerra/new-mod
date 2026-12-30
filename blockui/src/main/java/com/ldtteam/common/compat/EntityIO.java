package com.ldtteam.common.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Entities to and from plain tags.
 */
public final class EntityIO
{
    private static final AtomicInteger DISPLAY_IDS = new AtomicInteger(Integer.MIN_VALUE / 2);

    private EntityIO()
    {
    }

    public static Optional<EntityType<?>> type(final HolderLookup.Provider provider, final CompoundTag tag)
    {
        return EntityType.by(TagIO.input(provider, tag));
    }

    public static <T extends Entity> @Nullable T create(final EntityType<T> type, final Level level)
    {
        final T entity = type.create(level, EntitySpawnReason.LOAD);
        if (entity != null && level.isClientSide())
        {
            entity.setId(nextDisplayId());
        }
        return entity;
    }

    /**
     * Since 26.2 an entity without an id cannot be drawn, and the levels of the client give none.
     *
     * @return an id for an entity made on the client only to be shown, out of the range of the server
     */
    public static int nextDisplayId()
    {
        return DISPLAY_IDS.decrementAndGet();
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
