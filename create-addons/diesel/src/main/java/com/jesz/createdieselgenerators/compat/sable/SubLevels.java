// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.compat.sable;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/** The vehicles of Sable, those of Create: Aeronautics for instance: their blocks are kept far away and only shown where the vehicle is. */
public final class SubLevels {
    private static final boolean PRESENT = ModList.get().isLoaded("sable");

    private SubLevels() {
    }

    /** Where a place on a vehicle is in the world, and any other place unchanged. */
    public static Vec3 toWorld(Level level, Vec3 pos) {
        return PRESENT ? Companion.toWorld(level, pos) : pos;
    }

    private static final class Companion {
        static Vec3 toWorld(Level level, Vec3 pos) {
            return SableCompanion.INSTANCE.projectOutOfSubLevel(level, pos);
        }
    }
}
