package com.minecolonies;

import com.minecolonies.api.util.constant.Constants;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldDataConfiguration;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Loads the data of all mods the way a world does, without starting a server.
 */
class DataPackTest
{
    private static final List<String> PROBLEMS = new CopyOnWriteArrayList<>();

    private static ReloadableServerResources                resources;
    private static LayeredRegistryAccess<RegistryLayer> registries;

    @BeforeAll
    static void load()
    {
        final AbstractAppender appender = new AbstractAppender("problems", null, null, true, Property.EMPTY_ARRAY)
        {
            @Override
            public void append(final LogEvent event)
            {
                if (event.getLevel().isMoreSpecificThan(Level.WARN))
                {
                    PROBLEMS.add(event.getLevel() + " " + event.getLoggerName() + ": " + event.getMessage().getFormattedMessage()
                        + (event.getThrown() == null ? "" : " / " + event.getThrown()));
                }
            }
        };
        appender.start();
        ((Logger) LogManager.getRootLogger()).addAppender(appender);

        final PackRepository packs = ServerPacksSource.createVanillaTrustedRepository();
        final WorldLoader.InitConfig config = new WorldLoader.InitConfig(
            new WorldLoader.PackConfig(packs, WorldDataConfiguration.DEFAULT, false, true),
            Commands.CommandSelection.DEDICATED,
            PermissionSet.ALL_PERMISSIONS);

        final Pair<ReloadableServerResources, LayeredRegistryAccess<RegistryLayer>> result = Util.blockUntilDone(executor -> WorldLoader.load(config,
            context -> new WorldLoader.DataLoadOutput<>(null, context.datapackDimensions()),
            (manager, managers, layers, cookie) -> {
                manager.close();
                return Pair.of(managers, layers);
            },
            Util.backgroundExecutor(),
            executor)).join();
        resources = result.getFirst();
        registries = result.getSecond();
        ((Logger) LogManager.getRootLogger()).removeAppender(appender);
    }

    @Test
    void loadsWithoutProblems()
    {
        assertEquals("", String.join("\n", PROBLEMS));
    }

    @Test
    void recipesAreLoaded()
    {
        final long recipes = resources.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.id().identifier().getNamespace().equals(Constants.MOD_ID)).count();
        assertTrue(recipes >= 158, "only " + recipes + " recipes");
    }
}
