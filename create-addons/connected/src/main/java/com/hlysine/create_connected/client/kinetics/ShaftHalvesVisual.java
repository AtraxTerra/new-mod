package com.hlysine.create_connected.client.kinetics;

import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityVisual;
import com.zurrtum.create.client.content.kinetics.base.RotatingInstance;
import com.zurrtum.create.client.flywheel.api.instance.Instance;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.instance.AbstractInstance;
import com.zurrtum.create.client.flywheel.lib.instance.FlatLit;
import com.zurrtum.create.client.flywheel.lib.model.Models;
import com.zurrtum.create.client.foundation.render.AllInstanceTypes;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.Direction;

import java.util.EnumMap;
import java.util.function.Consumer;

public class ShaftHalvesVisual<T extends KineticBlockEntity> extends KineticBlockEntityVisual<T> {

    private final EnumMap<Direction, RotatingInstance> shafts = new EnumMap<>(Direction.class);

    public ShaftHalvesVisual(VisualizationContext context, T blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);

        var instancer = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.chunkPartial(AllPartialModels.SHAFT_HALF));

        for (Direction face : Iterate.directions) {
            if (!ShaftHalves.has(blockEntity, blockState, face))
                continue;
            RotatingInstance shaft = instancer.createInstance();
            shaft.setup(blockEntity, face.getAxis(), ShaftHalves.speed(blockEntity, face))
                    .setPosition(getVisualPosition())
                    .rotateToFace(Direction.SOUTH, face)
                    .setChanged();
            shafts.put(face, shaft);
        }
    }

    @Override
    public void update(float partialTick) {
        shafts.forEach((face, shaft) -> shaft
                .setup(blockEntity, face.getAxis(), ShaftHalves.speed(blockEntity, face))
                .setChanged());
    }

    @Override
    public void updateLight(float partialTick) {
        relight(shafts.values().toArray(FlatLit[]::new));
    }

    @Override
    protected void _delete() {
        shafts.values().forEach(AbstractInstance::delete);
        shafts.clear();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        shafts.values().forEach(consumer);
    }
}
