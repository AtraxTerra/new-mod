package fr.atraxterra.createntm.heat;

import com.hbm.api.tile.HeatHandler;
import com.zurrtum.create.api.boiler.BoilerHeater;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import fr.atraxterra.createntm.NtmConfig;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jspecify.annotations.Nullable;

/**
 * The heat of NTM under the machines of Create.
 *
 * <p>A heater of NTM gives its heat through one block, the middle of its top. A tank or a basin of Create on that block takes from it, in
 * place of a Blaze Burner.
 */
public final class HeatPorts {
    public static final BlockCapability<HeatHandler, Direction> HEAT =
        BlockCapability.create(Identifier.fromNamespaceAndPath("hbm", "heat_source"), HeatHandler.class, Direction.class);
    /** A boiler takes the heat of the next second at once. */
    public static final int PERIOD = 20;
    /** How long a heated recipe keeps a basin busy, at the least, for the count of the heat it takes. */
    private static final int RECIPE_TICKS = 40;
    /** What a heater has to hold for a basin: an instant of a firebox, and more than a firebox can ever hold. */
    private static final int KINDLED_FROM = 10_000;
    private static final int SEETHING_FROM = 200_000;

    private HeatPorts() {
    }

    /** The heater of NTM which gives its heat at this place, unless it is the burner of Create, which Create knows better. */
    private static @Nullable HeatHandler heater(Level level, BlockPos pos) {
        HeatHandler heater = HEAT.getCapability(level, pos, null, null, null);
        return heater instanceof BurnerHeat ? null : heater;
    }

    /**
     * Takes the heat of one period for a boiler.
     *
     * @param levels the heat levels given at each place under the boiler, updated
     * @return true if they changed
     */
    public static boolean heatBoiler(Level level, FluidTankBlockEntity boiler, Long2IntMap levels) {
        int left = boiler.boiler.getMaxHeatLevelForBoilerSize(boiler.getTotalTankSize());
        int price = NtmConfig.get(NtmConfig.HEAT_PER_LEVEL) * PERIOD;
        boolean changed = false;
        BlockPos corner = boiler.getBlockPos().below();
        for (int x = 0; x < boiler.getWidth(); x++) {
            for (int z = 0; z < boiler.getWidth(); z++) {
                BlockPos pos = corner.offset(x, 0, z);
                HeatHandler heater = heater(level, pos);
                int given = 0;
                if (heater != null && BoilerHeater.REGISTRY.get(level.getBlockState(pos)) == null) {
                    given = Math.min(left, heater.getHeatStored() / price);
                    if (given > 0) {
                        heater.drainHeat(given * price);
                        left -= given;
                    }
                }
                changed |= (given == 0 ? levels.remove(pos.asLong()) : levels.put(pos.asLong(), given)) != given;
            }
        }
        return changed;
    }

    /** The heat of a basin over a heater of NTM. */
    public static HeatLevel ofBasin(Level level, BlockPos under) {
        HeatHandler heater = heater(level, under);
        if (heater == null) {
            return HeatLevel.NONE;
        }
        int stored = heater.getHeatStored();
        return stored >= SEETHING_FROM ? HeatLevel.SEETHING : stored >= KINDLED_FROM ? HeatLevel.KINDLED : HeatLevel.NONE;
    }

    private static int price(HeatCondition needed) {
        return NtmConfig.get(NtmConfig.HEAT_PER_LEVEL) * RECIPE_TICKS * needed.ordinal();
    }

    /** How many recipes the heat of a heater is enough for, at least the one it was lit for. */
    public static int recipesIn(Level level, BlockPos under, HeatCondition needed) {
        HeatHandler heater = needed == HeatCondition.NONE ? null : heater(level, under);
        return heater == null ? 0 : Math.max(1, heater.getHeatStored() / price(needed));
    }

    /** A heated recipe was made: its heat is spent. */
    public static void spend(Level level, BlockPos under, HeatCondition needed) {
        HeatHandler heater = needed == HeatCondition.NONE ? null : heater(level, under);
        if (heater != null) {
            heater.drainHeat(price(needed));
        }
    }
}
