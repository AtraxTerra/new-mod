package fr.atraxterra.createntm.display;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.redstoneoverradio.RadioValueProvider;
import com.hbm.blockentity.machine.pile.PileLoaderBlockEntity;
import com.hbm.blockentity.machine.storage.FluidBarrelBlockEntity;
import com.hbm.blockentity.machine.storage.FluidTankBlockEntity;
import com.hbm.blockentity.machine.storage.MassStorageBlockEntity;
import com.hbm.blockentity.network.CableGaugeBlockEntity;
import com.hbm.interfaces.RigidPistonStructure;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import com.zurrtum.create.content.redstone.displayLink.target.DisplayTargetStats;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

/**
 * What the machines of NTM tell over the radio, on the displays of Create: the heat of a reactor, the charge of a battery, the radiation at
 * a Geiger counter.
 */
public final class ReadingsDisplaySource extends DisplaySource {
    public static final BlockCapability<RadioValueProvider, Direction> READINGS =
        BlockCapability.create(Identifier.fromNamespaceAndPath("hbm", "ror_value_provider"), RadioValueProvider.class, Direction.class);
    /** Which reading: 0 for all of them, one line each. */
    public static final String CHOICE = "Reading";
    private static final String VALUE = "VAL:";
    private static final int LINES_OF_A_PAGE = 8;

    /** The machine at this place. A machine of many blocks only answers from a few of them: its core does for the others. */
    public static @Nullable RadioValueProvider at(@Nullable LevelAccessor level, BlockPos pos) {
        if (!(level instanceof Level world) || !world.isLoaded(pos)) {
            return null;
        }
        BlockState state = world.getBlockState(pos);
        RadioValueProvider here = READINGS.getCapability(world, pos, state, null, null);
        if (here != null || !(state.getBlock() instanceof RigidPistonStructure structure)) {
            return here;
        }
        BlockPos core = structure.rigidStructureCore(world, pos);
        return core == null || !world.isLoaded(core) ? null : READINGS.getCapability(world, core, null, null, null);
    }

    /** The names of the values, without the orders that the machine takes. */
    public static List<String> names(RadioValueProvider machine) {
        List<String> names = new ArrayList<>();
        for (String line : machine.getFunctionInfo()) {
            if (line.startsWith(VALUE)) {
                names.add(line.substring(VALUE.length()));
            }
        }
        return names;
    }

    /** The name of a value in the language of the player. The machines with four units number theirs: progress1 to progress4. */
    public static MutableComponent title(String name) {
        char last = name.charAt(name.length() - 1);
        if (Character.isDigit(last) && !name.equals("co2")) {
            return title(name.substring(0, name.length() - 1)).append(" " + last);
        }
        return Component.translatableWithFallback("create_ntm.reading." + name.toLowerCase(Locale.ROOT), name);
    }

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        RadioValueProvider machine = at(context.level(), context.getSourcePos());
        if (machine == null) {
            return EMPTY;
        }
        List<String> names = names(machine);
        int choice = context.sourceConfig().getIntOr(CHOICE, 0);
        if (choice > 0 && choice <= names.size()) {
            String label = context.sourceConfig().getStringOr("Label", "");
            MutableComponent value = value(machine, names.get(choice - 1));
            return List.of(label.isEmpty() ? value : Component.literal(label + " ").append(value));
        }
        boolean book = context.getTargetBlockEntity() instanceof LecternBlockEntity;
        List<MutableComponent> lines = new ArrayList<>();
        for (String name : names) {
            MutableComponent line = Component.translatable("create_ntm.reading", title(name), value(machine, name));
            int at = lines.size() - 1;
            if (book && at >= 0 && lines.get(at).getSiblings().size() < 2 * (LINES_OF_A_PAGE - 1)) {
                lines.get(at).append("\n").append(line);
            } else if (lines.size() < stats.maxRows()) {
                lines.add(line);
            }
        }
        return lines.isEmpty() ? EMPTY : lines;
    }

    private static MutableComponent value(RadioValueProvider machine, String name) {
        FluidTankNTM tank = !name.equals("type") ? null : machine instanceof FluidBarrelBlockEntity barrel ? barrel.tank
            : machine instanceof FluidTankBlockEntity large ? large.tank : null;
        if (tank != null && tank.getTankType() != null && tank.getTankType() != Fluids.EMPTY) {
            return new FluidStack(tank.getTankType(), 1).getHoverName().copy();
        }
        String value = machine.getRadioValue(VALUE + name);
        if (value == null) {
            // The oil burner tells of its burnRate and answers to burnrate
            value = machine.getRadioValue(VALUE + name.toLowerCase(Locale.ROOT));
        }
        return Component.literal(value == null || value.isEmpty() ? "-" : value + unit(machine, name));
    }

    private static String unit(RadioValueProvider machine, String name) {
        boolean energy = machine instanceof EnergyHandler || machine instanceof CableGaugeBlockEntity;
        return switch (name) {
            case "fill", "maxfill" -> machine instanceof MassStorageBlockEntity ? "" : energy ? " HE" : " mB";
            case "delta", "deltatick" -> energy ? " HE/t" : " mB/t";
            case "deltasecond" -> energy ? " HE/s" : " mB/s";
            case "fillpercent", "turbinepercent", "durabilitypercent", "deppercent", "extraction" -> "%";
            case "depletion" -> machine instanceof PileLoaderBlockEntity ? "" : "%";
            case "columnheat", "rodheat" -> " \u00b0C";
            case "rad" -> " RAD/s";
            default -> "";
        };
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
