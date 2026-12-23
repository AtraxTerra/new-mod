package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.trains;

import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.client.content.contraptions.render.ContraptionVisual;
import com.zurrtum.create.content.trains.entity.CarriageContraptionEntity;
import com.zurrtum.create.client.content.trains.entity.CarriageContraptionVisual;
import com.zurrtum.create.client.flywheel.api.visualization.VisualizationContext;
import com.zurrtum.create.client.flywheel.lib.transform.PoseTransformStack;
import com.zurrtum.create.client.flywheel.lib.transform.Translate;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.neoforge.compatibility.flywheel.FlywheelCompatNeoForge;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CarriageContraptionVisual.class)
public abstract class CarriageContraptionVisualMixin extends ContraptionVisual<CarriageContraptionEntity> {

    public CarriageContraptionVisualMixin(final VisualizationContext ctx, final CarriageContraptionEntity entity, final float partialTick) {
        super(ctx, entity, partialTick);
    }

    @Redirect(method = "animate", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/client/flywheel/lib/transform/PoseTransformStack;translate(Lorg/joml/Vector3fc;)Lcom/zurrtum/create/client/flywheel/lib/transform/Translate;"))
    private Translate sable$translate(final PoseTransformStack instance, final Vector3fc vector3fc, @Local final Vector3f visualPosition, @Local(argsOnly = true) final float partialTick) {
        final Pose3dc pose = FlywheelCompatNeoForge.getRenderPose(this.entity);

        if (pose == null) {
            instance.translate(vector3fc);
            return instance;
        }

        final Vec3 pos = this.entity.position();
        final double entityX = Mth.lerp(partialTick, this.entity.xOld, pos.x);
        final double entityY = Mth.lerp(partialTick, this.entity.yOld, pos.y);
        final double entityZ = Mth.lerp(partialTick, this.entity.zOld, pos.z);

        final Vec3i origin = this.renderOrigin();
        final Vec3 renderPos = pose.transformPosition(new Vec3(entityX, entityY, entityZ)).subtract(origin.getX(), origin.getY(), origin.getZ());

        instance.translate(renderPos.x, renderPos.y, renderPos.z);
        instance.rotate(new Quaternionf(pose.orientation()));
        return instance;
    }
}
