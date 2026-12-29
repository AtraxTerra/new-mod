package com.jesz.createdieselgenerators.api;

import com.zurrtum.create.content.processing.basin.BasinBlockEntity;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** The heat under a square of blocks: the burners of Create, and the heaters the other mods have registered here. */
public final class HeatSources {
    private static final List<HeatSource> SOURCES = new CopyOnWriteArrayList<>();

    private HeatSources() {
    }

    public static void register(HeatSource source) {
        SOURCES.add(source);
    }

    /** Whether the heat can change without a change of the blocks, and has to be looked at from time to time. */
    public static boolean mayDrift() {
        return !SOURCES.isEmpty();
    }

    private static HeatLevel at(Level level, BlockPos pos) {
        HeatLevel heat = BasinBlockEntity.getHeatLevelOf(level.getBlockState(pos));
        for (HeatSource source : SOURCES) {
            if (heat != HeatLevel.NONE)
                break;
            heat = source.heatAt(level, pos);
        }
        return heat;
    }

    /** The highest heat under a square of blocks, whose lowest corner is given. */
    public static HeatLevel highest(Level level, BlockPos corner, int width) {
        HeatLevel highest = HeatLevel.NONE;
        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(width - 1, 0, width - 1))) {
            HeatLevel heat = at(level, pos);
            if (!highest.isAtLeast(heat))
                highest = heat;
        }
        return highest;
    }

    /** The burners of exactly this heat, no more than there are blocks. */
    public static int count(Level level, BlockPos corner, int width, HeatLevel heat) {
        int burners = 0;
        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(width - 1, 0, width - 1))) {
            if (BasinBlockEntity.getHeatLevelOf(level.getBlockState(pos)) == heat) {
                burners++;
                continue;
            }
            for (HeatSource source : SOURCES) {
                if (heat != HeatLevel.NONE && source.heatAt(level, pos) == heat) {
                    burners += source.burnersAt(level, pos, heat);
                    break;
                }
            }
        }
        return Math.min(burners, width * width);
    }

    /** A recipe was made: takes its heat from the heater which has the most of it. The burners of Create burn whatever is above them. */
    public static void spend(Level level, BlockPos corner, int width, HeatCondition needed) {
        if (needed == HeatCondition.NONE || SOURCES.isEmpty())
            return;
        HeatSource best = null;
        BlockPos where = null;
        int most = 0;
        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(width - 1, 0, width - 1))) {
            if (BasinBlockEntity.getHeatLevelOf(level.getBlockState(pos)) != HeatLevel.NONE)
                continue;
            for (HeatSource source : SOURCES) {
                HeatLevel heat = source.heatAt(level, pos);
                int burners = heat == HeatLevel.NONE ? 0 : source.burnersAt(level, pos, heat);
                if (burners > most) {
                    most = burners;
                    best = source;
                    where = pos.immutable();
                }
            }
        }
        if (best != null)
            best.spend(level, where, needed);
    }
}
