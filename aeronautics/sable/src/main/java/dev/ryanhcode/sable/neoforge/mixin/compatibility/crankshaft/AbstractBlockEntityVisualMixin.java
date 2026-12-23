package dev.ryanhcode.sable.neoforge.mixin.compatibility.crankshaft;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBlockEntityVisual.class, remap = false)
public class AbstractBlockEntityVisualMixin {

    @Shadow
    @Final
    protected BlockPos pos;

    @WrapOperation(method = {"computePackedLight", "relight*"}, at = @At(value = "INVOKE", target = "Ldev/engine_room/flywheel/lib/util/LevelRenderer;getLightColor(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I"), require = 1)
    private int sable$getLightColor(final Level level, final BlockPos blockPos, final Operation<Integer> original) {
        final int color = original.call(level, blockPos);
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockPos);
        return subLevel == null ? color : subLevel.scaleLightColor(color);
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
    @ModifyExpressionValue(method = "doDistanceLimitThisFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$localCamera(final Vec3 original) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(this.pos);
        return subLevel == null ? original : subLevel.renderPose().transformPositionInverse(original);
    }
}
