package dev.ryanhcode.sable.neoforge.mixin.compatibility.flywheel;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.client.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlockEntityVisual.class)
public class AbstractBlockEntityVisualMixin {

    @Shadow
    @Final
    protected BlockPos pos;

    @WrapOperation(method = "relight*", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/LightCoordsUtil;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I"))
    private int sable$getLightColor(final BlockAndLightGetter level, final BlockPos blockPos, final Operation<Integer> original) {
        final int color = original.call(level, blockPos);
        return Sable.HELPER.getContainingClient(blockPos) instanceof final ClientSubLevel subLevel ? subLevel.scaleLightColor(color) : color;
    }

    /**
     * The frustum is in the coordinates of the level, the visual in the ones of its sub-level
     */
    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void sable$alwaysVisible(final FrustumIntersection frustum, final CallbackInfoReturnable<Boolean> cir) {
        if (Sable.HELPER.getContainingClient(this.pos) != null) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Far visuals are animated less often: measure from where the visual is drawn
     */
    @ModifyArg(method = "doDistanceLimitThisFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distToCenterSqr(Lnet/minecraft/core/Position;)D"))
    private Position sable$localCamera(final Position original) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(this.pos);
        return subLevel == null ? original : subLevel.renderPose().transformPositionInverse((Vec3) original);
    }
}
