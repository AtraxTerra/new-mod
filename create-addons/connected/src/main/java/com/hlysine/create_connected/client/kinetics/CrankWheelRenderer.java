package com.hlysine.create_connected.client.kinetics;

import com.hlysine.create_connected.client.CCPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.crank.HandCrankRenderer;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.crank.HandCrankBlockEntity;
import com.zurrtum.create.content.kinetics.simpleRelays.ICogWheel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.core.Direction;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A hand crank with the models of a cogwheel.
 */
public class CrankWheelRenderer extends HandCrankRenderer {

    public CrankWheelRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void extractRenderState(HandCrankBlockEntity be, HandCrankRenderState state, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumbling) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
        Direction facing = state.blockState.getValue(BlockStateProperties.FACING);
        Direction.Axis axis = facing.getAxis();
        Direction direction = axis.getPositive();
        boolean large = ICogWheel.isLargeCog(state.blockState);
        int color = KineticBlockEntityRenderer.getTintColor(be);

        state.angle = KineticBlockEntityRenderer.getRotateAngleWithoutBeOffset(axis, direction, be, state, level);
        state.model = CachedBuffers.partialFacingVertical(large ? CCPartialModels.LARGE_CRANK_WHEEL_BASE : CCPartialModels.CRANK_WHEEL_BASE, state.blockState, facing)
                .cardinalLighting(cardinalLighting).light(state.lightCoords).color(color).extractRenderState();
        state.handleAngle = KineticBlockEntityRenderer.getRotateAngle(getHandCrankIndependentAngle(be, partialTicks), direction);
        state.handle = CachedBuffers.partialFacing(large ? CCPartialModels.LARGE_CRANK_WHEEL_HANDLE : CCPartialModels.CRANK_WHEEL_HANDLE, state.blockState, facing.getOpposite())
                .cardinalLighting(cardinalLighting).light(state.lightCoords).color(color).extractRenderState();
    }
}
