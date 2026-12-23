package dev.eriksonn.aeronautics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.contraptions.render.ControlledContraptionVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.contraption.PropellerBearingContraptionEntity;

public class PropellerContraptionVisual extends ControlledContraptionVisual {

    public PropellerContraptionVisual(final VisualizationContext ctx, final ControlledContraptionEntity entity, final float partialTick) {
        super(ctx, entity, partialTick);
    }

    @Override
    public void transform(final PoseStack ms, final float partialTicks) {
        PropellerContraptionRenderer.transform((PropellerBearingContraptionEntity) this.entity, ms.last(), partialTicks);
    }
}
