package com.hlysine.create_connected.client.kinetics;

import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityVisual;
import com.zurrtum.create.client.content.kinetics.base.RotatingInstance;
import com.zurrtum.create.client.flywheel.api.instance.Instance;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.model.Models;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.client.foundation.render.AllInstanceTypes;
import com.zurrtum.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.function.Consumer;

public class ChainCogwheelVisual extends KineticBlockEntityVisual<SimpleKineticBlockEntity> {
    private final RotatingInstance cogwheel;
    private final RotatingInstance shaft;

    public ChainCogwheelVisual(VisualizationContext context, SimpleKineticBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);
        cogwheel = part(AllPartialModels.SHAFTLESS_COGWHEEL);
        shaft = part(AllPartialModels.SHAFT);
    }

    private RotatingInstance part(PartialModel model) {
        RotatingInstance instance = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.chunkPartial(model)).createInstance();
        instance.setup(blockEntity)
                .setPosition(getVisualPosition())
                .rotateToFace(rotationAxis().getPositive())
                .setChanged();
        return instance;
    }

    /**
     * The teeth stick out of the block.
     */
    @Override
    public void setSectionCollector(SectionCollector sectionCollector) {
        switch (blockState.getValue(BlockStateProperties.AXIS)) {
            case X -> setSectionCollector(sectionCollector, 0, -1, -1, 0, 1, 1);
            case Y -> setSectionCollector(sectionCollector, -1, 0, -1, 1, 0, 1);
            default -> setSectionCollector(sectionCollector, -1, -1, 0, 1, 1, 0);
        }
    }

    @Override
    public void update(float partialTick) {
        cogwheel.setup(blockEntity).setChanged();
        shaft.setup(blockEntity).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(cogwheel, shaft);
    }

    @Override
    protected void _delete() {
        cogwheel.delete();
        shaft.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(cogwheel);
        consumer.accept(shaft);
    }
}
