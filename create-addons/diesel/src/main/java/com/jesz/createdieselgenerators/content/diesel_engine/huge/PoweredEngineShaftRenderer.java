// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.content.diesel_engine.huge;

import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer.KineticRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class PoweredEngineShaftRenderer extends KineticBlockEntityRenderer<PoweredEngineShaftBlockEntity, KineticRenderState> {
    public PoweredEngineShaftRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(PoweredEngineShaftBlockEntity be, KineticRenderState state) {
        return CachedBuffers.partialFacingVertical(AllPartialModels.POWERED_SHAFT, state.blockState, state.direction);
    }
}
