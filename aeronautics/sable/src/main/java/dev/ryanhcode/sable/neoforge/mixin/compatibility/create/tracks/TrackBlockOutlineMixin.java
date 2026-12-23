package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.tracks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.content.trains.track.BezierConnection;
import com.zurrtum.create.content.trains.track.TrackBlockEntity;
import com.zurrtum.create.client.content.trains.track.TrackBlockOutline;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrackBlockOutline.class)
public class TrackBlockOutlineMixin {

    /**
     * Draws the selected part of a curve at the pose of its sub-level
     */
    @WrapOperation(method = "drawCurveSelection", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", ordinal = 0))
    private static void sable$translateCurveFactoringSubLevels(final PoseStack instance, final double x, final double y, final double z, final Operation<Void> original, @Local(argsOnly = true) final Vec3 camera) {
        final Vec3 pos = camera.add(x, y, z);

        if (!(Sable.HELPER.getContainingClient(pos) instanceof final ClientSubLevel subLevel)) {
            original.call(instance, x, y, z);
            return;
        }

        final Vec3 worldPos = subLevel.renderPose().transformPosition(pos).subtract(camera);
        original.call(instance, worldPos.x, worldPos.y, worldPos.z);
        instance.mulPose(new Quaternionf(subLevel.renderPose().orientation()));
    }

    /**
     * Provides the subLevel to the other 2 redirects so that the curve can translate its bounds and position to world space
     */
    @Inject(method = "pickCurves", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/trains/track/BezierConnection;isPrimary()Z"))
    private static void sable$findBlockEntitySubLevel(final CallbackInfo ci,
                                                      @Share("currentBlockEntitySubLevel") final LocalRef<ClientSubLevel> subLevel,
                                                      @Local(name = "be") final TrackBlockEntity be) {
        subLevel.set((ClientSubLevel) Sable.HELPER.getContaining(be));
    }

    @Redirect(method = "pickCurves", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/trains/track/BezierConnection;getBounds()Lnet/minecraft/world/phys/AABB;"))
    private static AABB sable$getWorldSpaceBounds(final BezierConnection instance,
                                                  @Share("currentBlockEntitySubLevel") final LocalRef<ClientSubLevel> subLevel,
                                                  @Local(name = "bc") final BezierConnection bc) {
        if (subLevel.get() == null) {
            return instance.getBounds();
        }

        final float partialTicks = AnimationTickHolder.getPartialTicks(Minecraft.getInstance().level);
        final BoundingBox3d localBounds = new BoundingBox3d(instance.getBounds()).transform(subLevel.get().renderPose(partialTicks));
        return localBounds.toMojang();
    }

    @Redirect(method = "pickCurves", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 sable$getEyePosition(final LocalPlayer entity, final float partialTicks) {
        return Sable.HELPER.getEyePositionInterpolated(entity, partialTicks);
    }

    @Redirect(method = "pickCurves", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"))
    private static double sable$distanceToHitSquared(final Vec3 vecA, final Vec3 vecB) {
        return Sable.HELPER.distanceSquaredWithSubLevels(Minecraft.getInstance().level, vecA, vecB);
    }

    @Redirect(method = "pickCurves", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", ordinal = 1))
    private static Vec3 sable$getLocalOrigin(final Vec3 origin,
                                             final Vec3 anchor,
                                             @Share("currentBlockEntitySubLevel") final LocalRef<ClientSubLevel> subLevel,
                                             @Local(name = "bc") final BezierConnection bc) {
        if (subLevel.get() == null) {
            return origin.subtract(anchor);
        }

        final float partialTicks = AnimationTickHolder.getPartialTicks(Minecraft.getInstance().level);
        final Vec3 localOrigin = subLevel.get().renderPose(partialTicks).transformPositionInverse(origin);
        return localOrigin.subtract(anchor);
    }

    @Redirect(method = "pickCurves", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", ordinal = 2))
    private static Vec3 sable$getLocalTarget(final Vec3 target,
                                             final Vec3 origin,
                                             @Share("currentBlockEntitySubLevel") final LocalRef<ClientSubLevel> subLevel,
                                             @Local(name = "bc") final BezierConnection bc) {
        if (subLevel.get() == null) {
            return target.subtract(origin);
        }

        final float partialTicks = AnimationTickHolder.getPartialTicks(Minecraft.getInstance().level);
        final Vec3 localTarget = subLevel.get().renderPose(partialTicks).transformPositionInverse(target);
        final Vec3 localOrigin = subLevel.get().renderPose(partialTicks).transformPositionInverse(origin);
        return localTarget.subtract(localOrigin);
    }

}