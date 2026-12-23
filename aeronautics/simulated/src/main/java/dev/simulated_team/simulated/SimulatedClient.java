package dev.simulated_team.simulated;

import dev.simulated_team.simulated.content.end_sea.EndSeaPhysicsData;
import dev.simulated_team.simulated.content.end_sea.EndSeaPhysics;
import dev.ryanhcode.sable.sublevel.render.SubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.DepthTint;
import dev.simulated_team.simulated.client.behaviour.SimBlockEntityBehaviours;
import dev.simulated_team.simulated.client.behaviour.SelectableDisplaySourceRender;
import dev.simulated_team.simulated.content.blocks.altitude_sensor.AltitudeSensorMovementRender;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.client.AllExtensions;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import com.zurrtum.create.client.content.contraptions.wrench.RadialWrenchMenu;
import dev.simulated_team.simulated.client.BlockPropertiesTooltip;
import dev.simulated_team.simulated.content.blocks.steering_wheel.SteeringWheelRenderer;
import dev.simulated_team.simulated.content.items.merging_glue.MergingGlueItemHandler;
import dev.simulated_team.simulated.content.items.plunger_launcher.PlungerLauncherItemRenderer;
import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffClientHandler;
import dev.simulated_team.simulated.index.SimBlocks;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.index.SimSpriteShifts;
import dev.simulated_team.simulated.index.SimResourceManagers;
import dev.simulated_team.simulated.index.ponder.SimPonderPlugin;
import com.zurrtum.create.client.catnip.render.SuperByteBufferCache;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;

public class SimulatedClient {

    public static final PhysicsStaffClientHandler PHYSICS_STAFF_CLIENT_HANDLER = new PhysicsStaffClientHandler();
    public static PlungerLauncherItemRenderer.RenderHandler PLUNGER_LAUNCHER_RENDER_HANDLER = new PlungerLauncherItemRenderer.RenderHandler();
	public static final MergingGlueItemHandler MERGING_GLUE_ITEM_HANDLER = new MergingGlueItemHandler();

    public static void init() {
        SimPartialModels.init();
        SimSpriteShifts.init();
        BlockPropertiesTooltip.init();
        SimResourceManagers.init();
        registerRadialWrenchMenuBlacklist();

        PonderIndex.addPlugin(new SimPonderPlugin());

        SuperByteBufferCache.getInstance().registerCompartment(SteeringWheelRenderer.STEERING_WHEEL);
    }

    /**
     * What needs the registered objects
     */
    public static void setup() {
        SimBlockEntityBehaviours.register();

        // Sub-levels get dark in the end sea
        SubLevelRenderDispatcher.get().setDepthTint(level -> {
            final EndSeaPhysics physics = EndSeaPhysicsData.of(level);
            return physics == null ? null : new DepthTint(physics.startY(), 30.0f, 0.172f, 0.156f, 0.218f);
        });

        Simulated.getRegistrate().getAll(CreateRegistryKeys.DISPLAY_SOURCE).forEach(source -> SelectableDisplaySourceRender.attach(source.get()));
        MovementBehaviour.REGISTRY.get(SimBlocks.ALTITUDE_SENSOR.get()).attachRender = new AltitudeSensorMovementRender();
        AllExtensions.BIG_OUTLINE.add(SimBlocks.STEERING_WHEEL.get());

        SimBlocks.NAMEPLATES.forEach(block -> ItemDescription.useKey(block.get(), "block.simulated.nameplate"));
        ItemDescription.useKey(SimBlocks.IRON_HANDLE.get(), "block.simulated.handle");
        ItemDescription.useKey(SimBlocks.COPPER_HANDLE.get(), "block.simulated.handle");
        SimBlocks.DYED_HANDLES.forEach(block -> ItemDescription.useKey(block.get(), "block.simulated.handle"));
    }

    private static void registerRadialWrenchMenuBlacklist() {
        RadialWrenchMenu.registerBlacklistedBlock(SimBlocks.SWIVEL_BEARING.getId());
        RadialWrenchMenu.registerBlacklistedBlock(SimBlocks.SWIVEL_BEARING_LINK_BLOCK.getId());
        RadialWrenchMenu.registerBlacklistedBlock(SimBlocks.PAIRED_DOCKING_CONNECTOR.getId());
    }
}
