package com.ldtteam.common.compat;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.function.Consumer;

/**
 * Bridge between plain compound tags and the value input/output which block entities and entities are saved with.
 */
public final class TagIO
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final MapCodec<CompoundTag> WHOLE_TAG = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

    private TagIO()
    {
    }

    /**
     * @return everything stored in the given input
     */
    public static CompoundTag read(final ValueInput input)
    {
        return input.read(WHOLE_TAG).orElseGet(CompoundTag::new);
    }

    /**
     * Adds all entries of the tag to the output.
     */
    public static void write(final ValueOutput output, final CompoundTag tag)
    {
        output.store(WHOLE_TAG, tag);
    }

    /**
     * Wraps a tag, problems found while reading are logged.
     */
    public static ValueInput input(final HolderLookup.Provider provider, final CompoundTag tag)
    {
        return TagValueInput.create(new LoggingReporter(), provider, tag);
    }

    /**
     * @return tag with everything the writer stored
     */
    public static CompoundTag collect(final HolderLookup.Provider provider, final Consumer<ValueOutput> writer)
    {
        final TagValueOutput output = TagValueOutput.createWithContext(new LoggingReporter(), provider);
        writer.accept(output);
        return output.buildResult();
    }

    /**
     * @return registries of the level, or those of the running server while the level is not known yet
     */
    public static HolderLookup.Provider provider(@Nullable final Level level)
    {
        if (level != null)
        {
            return level.registryAccess();
        }
        final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? RegistryAccess.EMPTY : server.registryAccess();
    }

    private record LoggingReporter() implements ProblemReporter
    {
        @Override
        public ProblemReporter forChild(final PathElement path)
        {
            return this;
        }

        @Override
        public void report(final Problem problem)
        {
            LOGGER.warn("Problem while converting tag: {}", problem.description());
        }
    }
}
