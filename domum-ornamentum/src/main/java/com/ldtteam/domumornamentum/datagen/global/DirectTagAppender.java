package com.ldtteam.domumornamentum.datagen.global;

import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;

/**
 * Tag appender which accepts registry objects directly, since vanilla only takes {@link ResourceKey}s as of 26.2.
 */
public final class DirectTagAppender<T>
{
    private final TagAppender<T> parent;
    private final Function<T, ResourceKey<T>> keyGetter;

    private DirectTagAppender(final TagAppender<T> parent, final Function<T, ResourceKey<T>> keyGetter)
    {
        this.parent = parent;
        this.keyGetter = keyGetter;
    }

    @SuppressWarnings("deprecation")
    public static DirectTagAppender<Block> blocks(final TagAppender<Block> parent)
    {
        return new DirectTagAppender<>(parent, block -> block.builtInRegistryHolder().key());
    }

    @SuppressWarnings("deprecation")
    public static DirectTagAppender<Item> items(final TagAppender<Item> parent)
    {
        return new DirectTagAppender<>(parent, item -> item.builtInRegistryHolder().key());
    }

    @SafeVarargs
    public final DirectTagAppender<T> add(final T... values)
    {
        for (final T value : values)
        {
            parent.add(keyGetter.apply(value));
        }
        return this;
    }

    @SafeVarargs
    public final DirectTagAppender<T> addTags(final TagKey<T>... tags)
    {
        for (final TagKey<T> tag : tags)
        {
            parent.addTag(tag);
        }
        return this;
    }

    public DirectTagAppender<T> addTag(final TagKey<T> tag)
    {
        parent.addTag(tag);
        return this;
    }
}
