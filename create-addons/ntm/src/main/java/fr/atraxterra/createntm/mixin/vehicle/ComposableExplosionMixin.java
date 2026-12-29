package fr.atraxterra.createntm.mixin.vehicle;

import com.hbm.explosion.vanillant.BlastEffect;
import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.ExplosionBlockSelector;
import com.hbm.explosion.vanillant.interfaces.ExplosionBlockProcessor;
import com.hbm.explosion.vanillant.standard.ExplosionEntityProcessor;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fr.atraxterra.createntm.vehicle.VehicleBlasts;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Almost every explosion of NTM. One on a vehicle goes off where the vehicle is, and any reaches the vehicles around it. */
@Mixin(value = ComposableExplosion.class, remap = false)
public abstract class ComposableExplosionMixin {
    @Shadow
    private ExplosionBlockSelector selector;
    @Shadow
    private ExplosionBlockProcessor handler;
    @Shadow
    private ExplosionEntityProcessor sweep;
    @Shadow
    private BlastEffect[] effects;
    @Shadow
    protected Set<BlockPos> cells;
    @Shadow
    protected List<BlockPos> snapshot;

    @WrapMethod(method = "explode")
    private int createntm$whereTheVehicleIs(Operation<Integer> original) {
        ComposableExplosion blast = (ComposableExplosion) (Object) this;
        if (VehicleBlasts.carrier(blast.level(), blast.center()) != null) {
            Vec3 at = VehicleBlasts.inLevel(blast.level(), blast.center());
            ComposableExplosion moved = new ComposableExplosion(blast.level(), at.x, at.y, at.z, blast.radius(), blast.getDirectSourceEntity())
                .blockSelector(this.selector).blockProcessor(this.handler).entityProcessor(this.sweep).effects(this.effects);
            int broken = moved.explode();
            this.cells = moved.getAffectedBlocks();
            this.snapshot = moved.getBlockSnapshot();
            blast.getHitPlayers().putAll(moved.getHitPlayers());
            return broken;
        }
        int broken = original.call();
        if (this.selector != null && this.handler != null) {
            VehicleBlasts.reach(blast, this.selector, this.handler);
        }
        return broken;
    }
}
