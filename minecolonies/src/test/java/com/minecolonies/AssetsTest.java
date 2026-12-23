package com.minecolonies;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    void definitionsHaveItem() throws IOException
    {
        final Set<String> items = BuiltInRegistries.ITEM.keySet().stream().map(Identifier::toString).collect(Collectors.toSet());
        for (final String namespace : List.of("minecolonies", "structurize"))
        {
            try (Stream<Path> files = Files.list(projectRoot().resolve(namespace + "/build/resources/main/assets/" + namespace + "/items")))
            {
                assertEquals(List.of(), files.map(file -> namespace + ":" + file.getFileName().toString().replace(".json", "")).filter(id -> !items.contains(id)).sorted().toList());
            }
        }
    }

    @Test
    void blocksHaveBlockState()
    {
        assertEquals(List.of(), withoutFile(BuiltInRegistries.BLOCK, "blockstates", block -> true));
    }
}
