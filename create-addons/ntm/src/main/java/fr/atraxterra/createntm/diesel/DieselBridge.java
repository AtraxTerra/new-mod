package fr.atraxterra.createntm.diesel;

import com.jesz.createdieselgenerators.CDGBlockEntityTypes;
import com.jesz.createdieselgenerators.api.HeatSource;
import com.jesz.createdieselgenerators.api.HeatSources;
import com.jesz.createdieselgenerators.api.PumpjackStrokeEvent;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.zurrtum.create.content.processing.recipe.HeatCondition;
import fr.atraxterra.createntm.heat.BurnerHeat;
import fr.atraxterra.createntm.heat.HeatPorts;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Create: Diesel Generators, only when it is there. The fuels need no code: the tags of the fluids, the patches of their
 * properties and the fuel types are in the data of this mod.
 */
public final class DieselBridge {
    private DieselBridge() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(RegisterCapabilitiesEvent.class, event -> event.registerBlockEntity(
            HeatPorts.HEAT, CDGBlockEntityTypes.BURNER.get(), (burner, side) -> burner.getData(BurnerHeat.TYPE)
        ));
        HeatSources.register(new Heaters());
        NeoForge.EVENT_BUS.addListener(PumpjackStrokeEvent.class, Bubbles::pump);
    }

    /** The heaters of NTM under a distillation tower or a bulk fermenter, at the price of a basin. */
    private static final class Heaters implements HeatSource {
        @Override
        public HeatLevel heatAt(Level level, BlockPos pos) {
            return HeatPorts.ofBasin(level, pos);
        }

        @Override
        public int burnersAt(Level level, BlockPos pos, HeatLevel heat) {
            return HeatPorts.recipesIn(level, pos, heat == HeatLevel.SEETHING ? HeatCondition.SUPERHEATED : HeatCondition.HEATED);
        }

        @Override
        public void spend(Level level, BlockPos pos, HeatCondition needed) {
            HeatPorts.spend(level, pos, needed);
        }
    }
}
