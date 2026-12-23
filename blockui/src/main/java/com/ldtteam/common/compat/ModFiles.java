package com.ldtteam.common.compat;

import com.mojang.logging.LogUtils;
import net.neoforged.neoforgespi.language.IModInfo;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Access to files packed with a mod as nio paths. Mod files are either directories (dev) or jars.
 */
public final class ModFiles
{
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Opened jars, never closed because callers keep the returned paths.
     */
    private static final Map<Path, FileSystem> JARS = new HashMap<>();

    private ModFiles()
    {
    }

    /**
     * @return existing path inside of the mod file, null if the mod does not contain it
     */
    @Nullable
    public static synchronized Path find(final IModInfo mod, final String path)
    {
        for (final Path root : mod.getOwningFile().getFile().getContents().getContentRoots())
        {
            final Path found;
            if (Files.isDirectory(root))
            {
                found = root.resolve(path);
            }
            else if (Files.isRegularFile(root))
            {
                try
                {
                    FileSystem jar = JARS.get(root);
                    if (jar == null)
                    {
                        jar = FileSystems.newFileSystem(root);
                        JARS.put(root, jar);
                    }
                    found = jar.getPath("/" + path);
                }
                catch (final IOException e)
                {
                    LOGGER.warn("Unable to open mod file {}", root, e);
                    continue;
                }
            }
            else
            {
                continue;
            }

            if (Files.exists(found))
            {
                return found;
            }
        }
        return null;
    }
}
