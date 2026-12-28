package fr.atraxterra.createntm.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.content.kinetics.base.SingleKineticRenderState;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The shaft in front of the motor and of the alternator, turning. */
public class FrontShaftRenderer<T extends KineticBlockEntity> implements BlockEntityRenderer<T, SingleKineticRenderState> {
    public FrontShaftRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public SingleKineticRenderState createRenderState() {
        return new SingleKineticRenderState();
    }

    @Override
    public void extractRenderState(T machine, SingleKineticRenderState state, float partialTicks, Vec3 camera, @Nullable CrumblingOverlay breaking) {
        Level level = SmartBlockEntityRenderer.extractBase(machine, state, breaking);
        BlockState block = machine.getBlockState();
        Direction facing = block.getValue(BlockStateProperties.FACING);
        state.model = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, block, facing)
            .cardinalLighting(level).light(state.lightCoords).color(KineticBlockEntityRenderer.getTintColor(machine)).extractRenderState();
        state.angle = KineticBlockEntityRenderer.getRotateAngleWithoutBeOffset(facing.getAxis(), machine, state, level);
    }

    @Override
    public void submit(SingleKineticRenderState state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState camera) {
        state.submit(matrices, queue);
    }
}
