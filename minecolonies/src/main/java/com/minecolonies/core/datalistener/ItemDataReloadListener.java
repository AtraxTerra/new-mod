package com.minecolonies.core.datalistener;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.NotNull;

/**
 * Json reload listener whose data contains item stacks.
 * <p>
 * Items only know their default components once all listeners are done, stacks can not be created before that. The json is therefore read during the reload and interpreted right after it.
 */
public abstract class ItemDataReloadListener extends SimpleJsonResourceReloadListener<JsonElement>
{
    /**
     * Data waiting for the item components, in the order of the listeners.
     */
    private static final List<Runnable> PENDING = new ArrayList<>();

    protected ItemDataReloadListener(final Codec<JsonElement> codec, final FileToIdConverter lister)
    {
        super(codec, lister);
    }

    @Override
    protected final void apply(@NotNull final Map<Identifier, JsonElement> data, @NotNull final ResourceManager resourceManager, @NotNull final ProfilerFiller profiler)
    {
        final HolderLookup.Provider lookup = getRegistryLookup();
        PENDING.add(() -> {
            injectContext(ICondition.IContext.EMPTY, lookup);
            load(data, resourceManager, profiler);
            injectContext(ICondition.IContext.EMPTY, RegistryAccess.EMPTY);
        });
    }

    /**
     * Interprets the data, item stacks are available.
     */
    protected abstract void load(@NotNull final Map<Identifier, JsonElement> data, @NotNull final ResourceManager resourceManager, @NotNull final ProfilerFiller profiler);

    /**
     * Forgets the data of a reload which did not succeed.
     */
    public static void clearPending()
    {
        PENDING.clear();
    }

    /**
     * To be called once the item components are available.
     */
    public static void loadPending()
    {
        final List<Runnable> pending = List.copyOf(PENDING);
        PENDING.clear();
        pending.forEach(Runnable::run);
    }
}
