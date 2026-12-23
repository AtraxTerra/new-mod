package dev.ryanhcode.sable.mixin.entity.projectile;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ryanhcode.sable.Sable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Projectiles are moved to the location of their impact before they handle it. This keeps them in the world if a
 * sub-level was hit, as that location is in its plot then.
 */
@Mixin({ThrowableProjectile.class, AbstractHurtingProjectile.class})
public abstract class ProjectileImpactMixin extends Entity {

    public ProjectileImpactMixin(final EntityType<?> entityType, final Level level) {
        super(entityType, level);
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$stayInTheWorld(final Vec3 location) {
        if (Sable.HELPER.getContaining(this) != null) {
            return location;
        }

        return Sable.HELPER.projectOutOfSubLevel(this.level(), location);
    }
}
