package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.contraptions;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.contraptions.render.ContraptionVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualEmbedding;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.visual.AbstractEntityVisual;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.neoforge.compatibility.flywheel.FlywheelCompatNeoForge;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes the rendering of contraption visuals on sub-levels
 */
@Mixin(ContraptionVisual.class)
public abstract class ContraptionVisualMixin extends AbstractEntityVisual<AbstractContraptionEntity> {

    @Shadow
    @Final
    protected VisualEmbedding embedding;
    @Shadow
    @Final
    private PoseStack contraptionMatrix;

    public ContraptionVisualMixin(final VisualizationContext ctx, final AbstractContraptionEntity entity, final float partialTick) {
        super(ctx, entity, partialTick);
    }

    @Shadow
    public abstract void transform(PoseStack contraptionMatrix, float partialTick);

    @Inject(method = "setEmbeddingMatrices", at = @At(value = "HEAD"), cancellable = true)
    private void sable$setEmbeddingMatrices(final float partialTick, final CallbackInfo ci) {
        final Pose3dc renderPose = FlywheelCompatNeoForge.getRenderPose(this.entity);
        if (renderPose == null) return;

        final Vector3d pos = new Vector3d(this.entity.getX(), this.entity.getY(), this.entity.getZ());

        if (!this.entity.isPrevPosInvalid()) {
            pos.x = Mth.lerp(partialTick, this.entity.xo, pos.x);
            pos.y = Mth.lerp(partialTick, this.entity.yo, pos.y);
            pos.z = Mth.lerp(partialTick, this.entity.zo, pos.z);
        }

        final Vec3i origin = this.renderOrigin();
        renderPose.transformPosition(pos).sub(origin.getX(), origin.getY(), origin.getZ());

        this.contraptionMatrix.setIdentity();
        this.contraptionMatrix.translate(pos.x, pos.y, pos.z);
        this.contraptionMatrix.mulPose(new Quaternionf(renderPose.orientation()));
        this.transform(this.contraptionMatrix, partialTick);

        this.embedding.transforms(this.contraptionMatrix.last().pose(), this.contraptionMatrix.last().normal());
        ci.cancel();
    }
}
