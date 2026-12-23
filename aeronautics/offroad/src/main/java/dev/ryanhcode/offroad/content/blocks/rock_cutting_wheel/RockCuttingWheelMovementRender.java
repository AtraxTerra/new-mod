package dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderBehaviour;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderState;
import com.zurrtum.create.client.content.contraptions.render.ActorVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationManager;
import com.zurrtum.create.client.foundation.virtualWorld.VirtualRenderWorld;
import com.zurrtum.create.content.contraptions.behaviour.MovementContext;
import dev.simulated_team.simulated.client.render.RecordedGeometry;
import net.minecraft.client.gui.Font;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.joml.Matrix4f;

public class RockCuttingWheelMovementRender implements MovementRenderBehaviour {

    @Override
    public @Nullable MovementRenderState getRenderState(final Vec3 camera, final Font font, final MovementContext context, final VirtualRenderWorld renderWorld, final PoseStack.Pose transform, final Matrix4f worldMatrix) {
        if (VisualizationManager.supportsVisualization(context.world)) {
            return null;
        }

        initialize(context);
        final RecordedGeometry geometry = new RecordedGeometry();
        RockCuttingWheelRenderer.renderInContraption(context, renderWorld, transform, worldMatrix, geometry);
        return geometry::submit;
    }

    @Override
    public ActorVisual createVisual(final VisualizationContext visualizationContext, final VirtualRenderWorld simulationWorld, final MovementContext context) {
        initialize(context);
        return new RockCuttingWheelActorVisual(visualizationContext, simulationWorld, context);
    }

    private static void initialize(final MovementContext context) {
        if (context.temporaryData == null) {
            context.temporaryData = LerpedFloat.angular();
        }
    }
}
