package dev.ryanhcode.sable.mixin.sublevel_render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Extracts block entities in plots as seen from their sub-level.
 */
@Mixin(value = BlockEntityRenderDispatcher.class, priority = 2000)
public abstract class BlockEntityRenderDispatcherMixin {

    private static final String EXTRACT = "tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;ZLnet/minecraft/client/renderer/culling/Frustum;)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;";

    @WrapOperation(method = EXTRACT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/culling/Frustum;isVisible(Lnet/minecraft/world/phys/AABB;)Z"))
    private boolean sable$isVisible(final Frustum instance, final AABB bounds, final Operation<Boolean> original, @Local(argsOnly = true) final BlockEntity blockEntity) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);

        if (subLevel == null || bounds.isInfinite()) {
            return original.call(instance, bounds);
        }

        final BoundingBox3d box = new BoundingBox3d(bounds);
        return original.call(instance, box.transform(subLevel.renderPose(), box).toMojang());
    }

    @ModifyExpressionValue(method = EXTRACT, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;cameraPos:Lnet/minecraft/world/phys/Vec3;", opcode = Opcodes.GETFIELD))
    private Vec3 sable$localCamera(final Vec3 original, @Local(argsOnly = true) final BlockEntity blockEntity) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);
        return subLevel == null ? original : subLevel.renderPose().transformPositionInverse(original);
    }

    @ModifyReturnValue(method = EXTRACT, at = @At("RETURN"))
    private <S extends BlockEntityRenderState> @Nullable S sable$scaleLight(@Nullable final S original, @Local(argsOnly = true) final BlockEntity blockEntity) {
        if (original != null) {
            final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);

            if (subLevel != null) {
                original.lightCoords = subLevel.scaleLightColor(original.lightCoords);
            }
        }
        return original;
    }
}
