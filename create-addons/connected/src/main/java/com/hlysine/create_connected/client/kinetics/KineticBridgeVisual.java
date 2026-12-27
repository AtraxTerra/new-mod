package com.hlysine.create_connected.client.kinetics;

import com.hlysine.create_connected.client.CCPartialModels;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeBlock;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityVisual;
import com.zurrtum.create.client.content.kinetics.base.RotatingInstance;
import com.zurrtum.create.client.flywheel.api.instance.Instance;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.model.Models;
import com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import com.zurrtum.create.client.foundation.render.AllInstanceTypes;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.Direction;

import java.util.function.Consumer;

public class KineticBridgeVisual<T extends KineticBlockEntity> extends KineticBlockEntityVisual<T> {

    private final RotatingInstance shaft;
    private final RotatingInstance coupler;
    private final Direction outside;

    private KineticBridgeVisual(VisualizationContext context, T blockEntity, float partialTick, boolean isDestination) {
        super(context, blockEntity, partialTick);

        Direction facing = blockState.getValue(KineticBridgeBlock.FACING);
        outside = isDestination ? facing : facing.getOpposite();

        shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.chunkPartial(AllPartialModels.SHAFT_HALF))
                .createInstance();
        coupler = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.chunkPartial(isDestination ? CCPartialModels.KINETIC_BRIDGE_DESTINATION : CCPartialModels.KINETIC_BRIDGE_SOURCE))
                .createInstance();

        shaft.setup(blockEntity)
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, outside)
                .setChanged();
        coupler.setup(blockEntity)
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, outside)
                .setChanged();
    }

    public static <T extends KineticBlockEntity> SimpleBlockEntityVisualizer.Factory<T> factory(boolean isDestination) {
        return (context, blockEntity, partialTick) -> new KineticBridgeVisual<>(context, blockEntity, partialTick, isDestination);
    }

    @Override
    public void update(float partialTick) {
        shaft.setup(blockEntity).setChanged();
        coupler.setup(blockEntity).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(pos.relative(outside), shaft);
        relight(pos.relative(outside.getOpposite()), coupler);
    }

    @Override
    protected void _delete() {
        shaft.delete();
        coupler.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(shaft);
        consumer.accept(coupler);
    }
}
