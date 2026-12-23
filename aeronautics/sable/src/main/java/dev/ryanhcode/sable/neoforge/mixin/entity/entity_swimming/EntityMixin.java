package dev.ryanhcode.sable.neoforge.mixin.entity.entity_swimming;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = Entity.class, priority = 500)
public abstract class EntityMixin implements IEntityExtension {

    @Shadow
    private Level level;

    @Shadow
    private Vec3 position;

    @Shadow
    public abstract BlockPos blockPosition();

    @Shadow
    public abstract EntityFluidInteraction getFluidInteraction();

    @Override
    public boolean canStartSwimming() {
        final BlockPos globalBlockPos = this.blockPosition();
        FluidType feetFluid = this.level.getFluidState(globalBlockPos).getFluidType();

        if (feetFluid.isAir()) {
            for (final SubLevel subLevel : Sable.HELPER.getAllIntersecting(this.level, new BoundingBox3d(globalBlockPos).expand(0.5))) {
                feetFluid = this.level.getFluidState(BlockPos.containing(subLevel.lastPose().transformPositionInverse(this.position))).getFluidType();

                if (!feetFluid.isAir()) {
                    break;
                }
            }
        }

        final FluidType finalFeetFluid = feetFluid;
        return !feetFluid.isAir() && this.getFluidInteraction().isEyeInFluidMatching((Entity) (Object) this,
                (entity, type, height) -> entity.canSwimInFluidType(type) && entity.canSwimInFluidType(finalFeetFluid));
    }
}
