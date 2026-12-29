package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.MiniNukeAftermath;
import com.llamalad7.mixinextras.sugar.Local;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** What the bombs which do not use {@link com.hbm.explosion.MiniNukeExplosion} take from it: the cloud, the noise, the fallout. */
@Mixin(value = MiniNukeAftermath.class, remap = false)
public abstract class MiniNukeAftermathMixin {
    @ModifyVariable(method = {"cloud", "rollCloud", "report", "sound", "soundWithoutVibration", "fallout"}, at = @At("HEAD"), argsOnly = true)
    private static Vec3 createntm$outside(Vec3 at, @Local(argsOnly = true) Level level) {
        return VehicleBlasts.inLevel(level, at);
    }
}
