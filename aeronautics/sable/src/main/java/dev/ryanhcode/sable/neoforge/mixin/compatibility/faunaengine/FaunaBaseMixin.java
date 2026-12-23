package dev.ryanhcode.sable.neoforge.mixin.compatibility.faunaengine;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.LivingEntityMovementExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Gives the mind of a creature the place in the world of a roost on a sub-level, instead of its place in the plot.
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.chassis.FaunaBase", remap = false)
public abstract class FaunaBaseMixin extends Entity {

    public FaunaBaseMixin(final EntityType<?> type, final Level level) {
        super(type, level);
    }

    @ModifyExpressionValue(method = "roost", at = @At(value = "INVOKE", target = "Lnet/magister/liberanimalium/roost/RoostBlockEntity;getBlockPos()Lnet/minecraft/core/BlockPos;"))
    private BlockPos sable$roostInWorld(final BlockPos original, @Share("roostInWorld") final LocalRef<BlockPos> roostInWorld) {
        if (Sable.HELPER.getContaining(this.level(), original) == null) {
            return original;
        }

        final BlockPos inWorld = BlockPos.containing(Sable.HELPER.projectOutOfSubLevel(this.level(), Vec3.atCenterOf(original)));
        roostInWorld.set(inWorld);
        return inWorld;
    }

    /**
     * The bed is searched again every time the roost moves, so only the roost itself is a candidate.
     */
    @ModifyExpressionValue(method = "roost", at = {
            @At(value = "INVOKE", target = "Lnet/magister/liberanimalium/roost/RoostBlockEntity;footprintMin()Lnet/minecraft/core/BlockPos;"),
            @At(value = "INVOKE", target = "Lnet/magister/liberanimalium/roost/RoostBlockEntity;footprintMax()Lnet/minecraft/core/BlockPos;")
    })
    private BlockPos sable$footprintInWorld(final BlockPos original, @Share("roostInWorld") final LocalRef<BlockPos> roostInWorld) {
        final BlockPos inWorld = roostInWorld.get();
        return inWorld != null ? inWorld : original;
    }

    @ModifyExpressionValue(method = "wonAgainst", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;atCenterOf(Lnet/minecraft/core/Vec3i;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 sable$lostRoostInWorld(final Vec3 original) {
        return Sable.HELPER.projectOutOfSubLevel(this.level(), original);
    }

    @ModifyReturnValue(method = "home", at = @At("RETURN"))
    private Vec3 sable$homeInWorld(final Vec3 original) {
        if (original == null || !Sable.HELPER.isInPlotGrid(this.level(), SectionPos.blockToSectionCoord(original.x), SectionPos.blockToSectionCoord(original.z))) {
            return original;
        }

        // The sub-level can be gone
        return Sable.HELPER.getContaining(this.level(), original) == null ? null : Sable.HELPER.projectOutOfSubLevel(this.level(), original);
    }

    /**
     * Creatures that move with their own code call this for what Sable does at the end of it. It did not move them again
     * in 1.21.1, but does in 26.2, where the check for that has left it: none of them was ever on the ground.
     */
    @WrapOperation(method = "finishOnSubLevels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/TamableAnimal;travel(Lnet/minecraft/world/phys/Vec3;)V"))
    private void sable$onlyFinishTravel(final @Coerce Entity instance, final Vec3 input, final Operation<Void> original) {
        ((LivingEntityMovementExtension) instance).sable$finishTravel();
    }
}
