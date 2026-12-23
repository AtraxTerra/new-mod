package com.minecolonies;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks that everything registered can be drawn. The content of the files is checked by tools/check_assets.py.
 */
class AssetsTest
{
    private static final Map<String, String> PROJECTS =
        Map.of("minecolonies", "minecolonies", "structurize", "structurize", "domum_ornamentum", "domum-ornamentum", "blockui", "blockui");

    private static <T> List<Identifier> withoutFile(final Registry<T> registry, final String folder, final Predicate<T> filter)
    {
        return registry.entrySet().stream()
            .filter(entry -> filter.test(entry.getValue()))
            .map(entry -> entry.getKey().identifier())
            .filter(id -> PROJECTS.containsKey(id.getNamespace()))
            .filter(id -> !Files.exists(projectRoot().resolve(PROJECTS.get(id.getNamespace()) + "/build/resources/main/assets/" + id.getNamespace() + "/" + folder + "/" + id.getPath() + ".json")))
            .sorted()
            .toList();
    }

    private static Path projectRoot()
    {
        return Path.of(System.getProperty("minecolonies.root"));
    }

    @Test
    void itemsHaveDefinition()
    {
        assertEquals(List.of(), withoutFile(BuiltInRegistries.ITEM, "items", item -> true));
    }

    @Test
    void blocksHaveBlockState()
    {
        assertEquals(List.of(), withoutFile(BuiltInRegistries.BLOCK, "blockstates", block -> true));
    }
}
