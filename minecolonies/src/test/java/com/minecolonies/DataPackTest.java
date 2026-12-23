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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Loads the data of all mods the way a world does, without starting a server.
 */
class DataPackTest
{
    private static List<String>                            problems;
    private static ReloadableServerResources                resources;
    private static LayeredRegistryAccess<RegistryLayer> registries;

    @BeforeAll
    static void load()
    {
        final LogProblems log = new LogProblems();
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
        problems = log.finish();
    }

    @Test
    void loadsWithoutProblems()
    {
        assertEquals("", String.join("\n", problems));
    }

    @Test
    void recipesAreLoaded()
    {
        final long recipes = resources.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.id().identifier().getNamespace().equals(Constants.MOD_ID)).count();
        assertTrue(recipes >= 158, "only " + recipes + " recipes");
    }
}
