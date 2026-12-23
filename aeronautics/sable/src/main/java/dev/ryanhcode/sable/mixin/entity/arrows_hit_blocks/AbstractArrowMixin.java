package dev.ryanhcode.sable.mixin.entity.arrows_hit_blocks;

import net.minecraft.world.phys.EntityHitResult;
import java.util.Collection;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.mixinhelpers.CanFallAtleastHelper;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes the delta movement that arrows get & the direction they face when they hit blocks
 */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin extends Entity {

    @Shadow
    protected abstract boolean isInGround();

    public AbstractArrowMixin(final EntityType<?> entityType, final Level level) {
        super(entityType, level);
    }

    /**
     * The arrow has already been moved to the hit location, which is in the plot if a sub-level was hit
     */
    @WrapOperation(method = "onHitBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;setPos(Lnet/minecraft/world/phys/Vec3;)V"))
    private void sable$stickToSubLevel(final AbstractArrow arrow, final Vec3 position, final Operation<Void> original, @Local(argsOnly = true) final BlockHitResult hitResult) {
        final Vec3 hit = hitResult.getLocation();
        final SubLevel subLevel = Sable.HELPER.getContaining(this.level(), hit);

        if (subLevel == null) {
            original.call(arrow, position);
            return;
        }

        final Vec3 localMovement = subLevel.logicalPose().transformNormalInverse(this.getDeltaMovement());

        if (!this.level().isClientSide() && !this.isInGround()) {
            RigidBodyHandle.of((ServerSubLevel) subLevel).applyImpulseAtPoint(hit, localMovement);
        }

        original.call(arrow, hit.subtract(localMovement.normalize().scale(0.05F)));

        this.setXRot((float) (Mth.atan2(localMovement.y, localMovement.horizontalDistance()) * 57.2957763671875));
        this.setYRot((float) (Mth.atan2(localMovement.x, localMovement.z) * 57.2957763671875));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    /**
     * Entities are searched for between both positions, so they have to be in the same space
     */
    @WrapOperation(method = "stepMoveAndHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;findHitEntities(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/Collection;"))
    private Collection<EntityHitResult> sable$findHitEntities(final AbstractArrow arrow, final Vec3 from, final Vec3 to, final Operation<Collection<EntityHitResult>> original) {
        return original.call(arrow, Sable.HELPER.projectOutOfSubLevel(this.level(), from), Sable.HELPER.projectOutOfSubLevel(this.level(), to));
    }

    @Inject(method = "startFalling", at = @At("TAIL"))
    private void sable$startFalling(final CallbackInfo ci) {
        final SubLevel subLevel = Sable.HELPER.getContaining(this);
        
        if (subLevel != null) {
            EntitySubLevelUtil.kickEntity(subLevel, this);
        }
    }

    @Redirect(method = "shouldFall", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/phys/AABB;)Z"))
    private boolean sable$noCollision(final Level level, final AABB aabb) {
        final boolean original = level.noCollision(this, aabb);

        if (!original) return false;

        return CanFallAtleastHelper.canFallAtleastWithSubLevels(level, aabb) == null;
    }
}
