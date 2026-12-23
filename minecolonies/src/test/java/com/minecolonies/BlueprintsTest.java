package com.minecolonies;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.blueprints.v1.BlueprintUtil;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reads all blueprints of the mod, most of them were saved by older versions of Minecraft.
 */
class BlueprintsTest
{
    /**
     * Blocks which can not be there: of the optional mod MultiPiston and shapes which Domum Ornamentum does not have in this version.
     */
    private static final Pattern KNOWN = Pattern.compile(".*missing: multipiston|unknown block (multipiston:multipistonblock|domum_ornamentum:shingle_steep(_lower)?)");

    /**
     * Problem to the number of blueprints which have it and one of them.
     */
    private final Map<String, String>  example = new ConcurrentHashMap<>();
    private final Map<String, Integer> count   = new ConcurrentHashMap<>();

    @Test
    void allBlueprintsCanBeRead() throws IOException
    {
        final Path root = Path.of(System.getProperty("minecolonies.root"), "minecolonies/build/resources/main/blueprints");
        final List<Path> files;
        try (Stream<Path> walk = Files.walk(root))
        {
            files = walk.filter(file -> file.toString().endsWith(".blueprint")).toList();
        }
        assertTrue(files.size() > 9000, "only " + files.size() + " blueprints");

        final LogProblems log = new LogProblems();
        files.parallelStream().forEach(file -> read(root.relativize(file).toString(), file));
        log.finish().forEach(line -> problem(line, "log"));

        assertEquals("", new TreeMap<>(count).entrySet().stream()
            .map(entry -> entry.getValue() + "x " + entry.getKey() + ", e.g. " + example.get(entry.getKey()))
            .collect(Collectors.joining("\n")));
    }

    private void read(final String name, final Path file)
    {
        try
        {
            final CompoundTag tag;
            try (var stream = Files.newInputStream(file))
            {
                tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
            }
            final Blueprint blueprint = BlueprintUtil.readBlueprintFromNBT(tag, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
            if (blueprint == null)
            {
                problem("not readable", name);
                return;
            }
            final var saved = tag.getListOrEmpty("palette");
            for (int i = 0; i < saved.size(); i++)
            {
                final String block = saved.getCompoundOrEmpty(i).getStringOr("Name", "");
                if (blueprint.getPalette()[i].isAir() && !block.endsWith("air"))
                {
                    problem("unknown block " + block, name);
                }
            }
        }
        catch (final IOException e)
        {
            throw new UncheckedIOException(e);
        }
        catch (final RuntimeException e)
        {
            problem(e.toString(), name);
        }
    }

    private void problem(final String problem, final String name)
    {
        if (KNOWN.matcher(problem).matches())
        {
            return;
        }
        count.merge(problem, 1, Integer::sum);
        example.putIfAbsent(problem, name);
    }
}
