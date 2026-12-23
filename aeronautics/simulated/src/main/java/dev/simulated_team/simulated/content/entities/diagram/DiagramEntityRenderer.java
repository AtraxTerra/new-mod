package dev.simulated_team.simulated.content.entities.diagram;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import dev.simulated_team.simulated.client.render.RecordedGeometry;
import dev.simulated_team.simulated.client.render.SimSheets;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import dev.simulated_team.simulated.index.SimPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import dev.simulated_team.simulated.client.render.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.level.block.Blocks;

public class DiagramEntityRenderer extends EntityRenderer<DiagramEntity, DiagramEntityRenderer.State> {

	public DiagramEntityRenderer(final EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final DiagramEntity entity, final State state, final float pt) {
		super.extractRenderState(entity, state, pt);
		state.geometry.clear();
		render(entity, entity.getYRot(pt), new PoseStack(), state.geometry, state.lightCoords);
	}

	@Override
	public void submit(final State state, final PoseStack ms, final SubmitNodeCollector collector, final CameraRenderState camera) {
		state.geometry.submit(ms, collector);
		super.submit(state, ms, collector, camera);
	}

	private static void render(final DiagramEntity entity, final float yaw, final PoseStack ms, final MultiBufferSource buffer, final int light) {
		final PartialModel partialModel = entity.size == 3 ? SimPartialModels.CONTRAPTION_DIAGRAM_3x3
			: entity.size == 2 ? SimPartialModels.CONTRAPTION_DIAGRAM_2x2 : SimPartialModels.CONTRAPTION_DIAGRAM_1x1;
		final SuperByteBuffer sbb = CachedBuffers.partial(partialModel, Blocks.AIR.defaultBlockState());
		sbb.rotateYDegrees(-yaw)
			.rotateXDegrees(90.0F + entity.getXRot())
			.translate(-.5, -1 / 32f, -.5);
        if (entity.size == 2) {
            sbb.translate(.5, 0, -.5);
        }

		sbb.disableDiffuse()
			.light(light)
			.renderInto(ms.last(), buffer.getBuffer(SimSheets.solid()));
	}

	public static class State extends EntityRenderState {
		final RecordedGeometry geometry = new RecordedGeometry();
	}

}
