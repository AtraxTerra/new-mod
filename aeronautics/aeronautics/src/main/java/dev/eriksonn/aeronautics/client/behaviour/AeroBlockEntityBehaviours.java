package dev.eriksonn.aeronautics.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import dev.eriksonn.aeronautics.index.AeroBlockEntityTypes;

import static com.zurrtum.create.api.behaviour.BlockEntityBehaviour.addClient;

/**
 * The client side of the values that players set on the blocks. The values themselves are kept by the behaviours the
 * block entities add.
 */
public final class AeroBlockEntityBehaviours {

    public static void register() {
        addClient(AeroBlockEntityTypes.HOT_AIR_BURNER.get(), be -> new HotAirScrollBehaviour(be, new HotAirBurnerValueBox()));
        addClient(AeroBlockEntityTypes.STEAM_VENT.get(), be -> new HotAirScrollBehaviour(be, new SteamVentValueBox(be)));
        addClient(AeroBlockEntityTypes.PROPELLER_BEARING.get(), be -> new ThrustDirectionScrollBehaviour(be, ScrollOptionBehaviour.getMovementModeSlot()));
        addClient(AeroBlockEntityTypes.GYROSCOPIC_PROPELLER_BEARING.get(), be -> new ThrustDirectionScrollBehaviour(be, new GyroscopicBearingValueBox()));
    }

    private AeroBlockEntityBehaviours() {
    }
}
