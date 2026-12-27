package com.hlysine.create_connected.client.fluidvessel;

import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.FluidRenderHelper;
import com.zurrtum.create.client.content.fluids.tank.FluidTankRenderer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.fluids.tank.FluidTankBlockEntity;
import com.zurrtum.create.infrastructure.fluids.FluidStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public class FluidVesselRenderer extends FluidTankRenderer {

    private static final Quaternionf[] SIDES = new Quaternionf[4];

    static {
        for (Direction d : Iterate.horizontalDirections)
            SIDES[d.get2DDataValue()] = Axis.YP.rotationDegrees(-d.toYRot() - 90);
    }

    public FluidVesselRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FluidTankRenderState createRenderState() {
        return new VesselRenderState();
    }

    @Override
    public void updateFluidTankState(FluidTankBlockEntity base, FluidTankRenderState state, float partialTicks, @Nullable CrumblingOverlay crumbling) {
        FluidVesselBlockEntity be = (FluidVesselBlockEntity) base;
        LerpedFloat fluidLevel = be.getFluidLevel();
        if (fluidLevel == null)
            return;

        float capSize = 1 / 4f;
        float tankHullSize = 1 / 16f + 1 / 128f;
        float minPuddleHeight = 1 / 16f;
        float totalHeight = be.getWidth() - 2 * tankHullSize - minPuddleHeight;

        float level = fluidLevel.getValue(partialTicks);
        if (level < 1 / (512f * totalHeight))
            return;
        float clampedLevel = Mth.clamp(level * totalHeight, 0, totalHeight);

        FluidStack fluidStack = be.getTankInventory().getFluid();
        if (fluidStack.isEmpty())
            return;

        boolean top = fluidStack.getFluid().getFluidType().isLighterThanAir();

        boolean alongX = be.getAxis() == Direction.Axis.X;
        float xMin = alongX ? capSize : tankHullSize;
        float xMax = alongX ? xMin + be.getHeight() - 2 * capSize : xMin + be.getWidth() - 2 * tankHullSize;
        float yMin = totalHeight + tankHullSize + minPuddleHeight - clampedLevel;
        float yMax = yMin + clampedLevel;

        if (top) {
            yMin += totalHeight - clampedLevel;
            yMax += totalHeight - clampedLevel;
        }

        float zMin = alongX ? tankHullSize : capSize;
        float zMax = alongX ? zMin + be.getWidth() - 2 * tankHullSize : zMin + be.getHeight() - 2 * capSize;

        Level world = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        state.translate = clampedLevel - totalHeight;
        state.fluid = FluidRenderHelper.extractFluidRenderState(
                world instanceof BlockAndTintGetter getter ? getter : null,
                state.blockPos,
                fluidStateModelSet,
                fluidStack.getFluid(),
                fluidStack.getComponentChanges(),
                xMin, yMin, zMin,
                xMax, yMax, zMax,
                state.lightCoords,
                false,
                true
        );
    }

    @Override
    public void updateBoilerState(FluidTankBlockEntity base, FluidTankRenderState renderState, float partialTicks, @Nullable CrumblingOverlay crumbling) {
        FluidVesselBlockEntity be = (FluidVesselBlockEntity) base;
        VesselRenderState state = (VesselRenderState) renderState;
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumbling);
        CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);

        boolean alongX = be.getAxis() == Direction.Axis.X;
        state.halfX = (alongX ? be.getHeight() : be.getWidth()) / 2f;
        state.halfZ = (alongX ? be.getWidth() : be.getHeight()) / 2f;
        System.arraycopy(be.boiler.occludedDirections, 0, state.occluded, 0, state.occluded.length);

        BoilerRenderState data = new BoilerRenderState();
        data.xRot = KineticBlockEntityRenderer.getXRotateAngle(-145 * be.boiler.gauge.getValue(partialTicks) + 90);
        data.gauge = CachedBuffers.partial(AllPartialModels.BOILER_GAUGE, state.blockState)
                .cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
        data.gaugeDial = CachedBuffers.partial(AllPartialModels.BOILER_GAUGE_DIAL, state.blockState)
                .cardinalLighting(cardinalLighting).light(state.lightCoords).extractRenderState();
        state.boiler = data;
    }

    @Override
    public void submit(FluidTankRenderState renderState, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        if (renderState.boiler == null || renderState.fluid != null) {
            super.submit(renderState, ms, queue, camera);
            return;
        }
        VesselRenderState state = (VesselRenderState) renderState;
        ms.translate(state.halfX, 0.5, state.halfZ);
        for (Direction d : Iterate.horizontalDirections) {
            if (state.occluded[d.get2DDataValue()])
                continue;
            // from the center of the vessel to its side, the gauge sticks out of it
            state.boiler.translateX = (d.getAxis() == Direction.Axis.X ? state.halfX : state.halfZ) - 0.875f;
            state.boiler.submit(ms, queue, SIDES[d.get2DDataValue()]);
        }
    }

    public static class VesselRenderState extends FluidTankRenderState {
        public float halfX;
        public float halfZ;
        public final boolean[] occluded = new boolean[4];
    }
}
