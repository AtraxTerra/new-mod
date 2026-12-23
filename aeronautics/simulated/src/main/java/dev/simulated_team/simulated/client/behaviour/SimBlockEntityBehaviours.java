package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.RotationDirectionScrollBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import dev.simulated_team.simulated.content.blocks.torsion_spring.TorsionSpringBlockEntity;
import dev.simulated_team.simulated.data.SimLang;
import dev.simulated_team.simulated.index.SimBlockEntityTypes;
import net.minecraft.network.chat.Component;

import static com.zurrtum.create.api.behaviour.BlockEntityBehaviour.addClient;

/**
 * The client side of the values and filters that players set on the blocks. The values themselves are kept by the
 * behaviours the block entities add.
 */
public final class SimBlockEntityBehaviours {

    public static void register() {
        addClient(SimBlockEntityTypes.TORSION_SPRING.get(), be -> new AngleLimitScrollBehaviour(be, new TorsionSpringValueBox()).onlyActiveWhen(((TorsionSpringBlockEntity) be)::showValue));
        addClient(SimBlockEntityTypes.STEERING_WHEEL.get(), be -> new AngleLimitScrollBehaviour(be, new SteeringWheelValueBox()));
        addClient(SimBlockEntityTypes.VELOCITY_SENSOR.get(), VelocitySensorScrollBehaviour::new);
        addClient(SimBlockEntityTypes.GIMBAL_SENSOR.get(), GimbalSensorScrollBehaviour::new);
        addClient(SimBlockEntityTypes.REDSTONE_ACCUMULATOR.get(), RedstoneAccumulatorScrollBehaviour::new);
        addClient(SimBlockEntityTypes.REDSTONE_INDUCTOR.get(), RedstoneInductorScrollBehaviour::new);
        addClient(SimBlockEntityTypes.PORTABLE_ENGINE.get(), be -> new RotationDirectionScrollBehaviour(be, Component.translatable("create.contraptions.windmill.rotation_direction"), new PortableEngineValueBox()));
        addClient(SimBlockEntityTypes.SWIVEL_BEARING.get(), LockingSettingScrollBehaviour::new);
        addClient(SimBlockEntityTypes.LASER_POINTER.get(), be -> new ScrollValueBehaviour<>(SimLang.translate("laser_pointer.max_length").component(), be, new LaserPointerRangeValueBox()));
        addClient(SimBlockEntityTypes.OPTICAL_SENSOR.get(), RangeScrollBehaviour::new);
        addClient(SimBlockEntityTypes.OPTICAL_SENSOR.get(), be -> new FilteringBehaviour<>(be, new OpticalSensorFilterValueBox()));
        addClient(SimBlockEntityTypes.LASER_SENSOR.get(), be -> new FilteringBehaviour<>(be, new LaserSensorFilterValueBox()));
        addClient(SimBlockEntityTypes.DIRECTIONAL_LINKED_RECEIVER.get(), LinkedReceiverBehaviour::new);
        addClient(SimBlockEntityTypes.MODULATING_LINKED_RECEIVER.get(), LinkedReceiverBehaviour::new);
    }

    private SimBlockEntityBehaviours() {
    }
}
