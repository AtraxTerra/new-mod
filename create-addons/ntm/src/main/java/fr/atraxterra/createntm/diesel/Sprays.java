package fr.atraxterra.createntm.diesel;

import com.hbm.entity.ModEntities;
import com.hbm.entity.projectile.ChemicalEntity;
import com.hbm.entity.projectile.ChemicalEntity.ChemicalStyle;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.jesz.createdieselgenerators.content.tools.ChemicalSprayerProjectileEntity;
import fr.atraxterra.createntm.mixin.diesel.ChemicalEntityAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * What the fluids of NTM do when the sprayer or the turret of Diesel Generators throws them: what its own chemical thrower makes
 * them do. A fuel has to be lit by the lighter, as with the fuels of Diesel Generators.
 */
public final class Sprays {
    /** How far a gas spreads around a jet, as in NTM. */
    private static final double CLOUD = 2.5;
    /** How long a jet of the sprayer stays in the air, for the strength of a gas. */
    private static final double LIFE = 60;

    private Sprays() {
    }

    /** The same jet, as NTM would have thrown it. It is asked what it does and never put in the world. */
    private static @Nullable ChemicalEntity asChemical(ChemicalSprayerProjectileEntity jet) {
        if (!(jet.level() instanceof ServerLevel level) || jet.cooling || jet.stack.isEmpty()) {
            return null;
        }
        Fluid fluid = NTMFluidProperties.kindOf(jet.stack.getFluid());
        if (!NTMFluidProperties.isOwn(fluid)) {
            return null;
        }
        ChemicalStyle style = ChemicalEntity.getStyleFromType(fluid);
        if (style == ChemicalStyle.NULL || !jet.fire && (style == ChemicalStyle.BURNING || style == ChemicalStyle.GASFLAME)) {
            return null;
        }
        ChemicalEntity chemical = jet.getOwner() instanceof LivingEntity thrower
            ? new ChemicalEntity(ModEntities.CHEMICAL.get(), level, thrower, 0, 0, 0) : new ChemicalEntity(ModEntities.CHEMICAL.get(), level);
        chemical.setFluid(fluid);
        chemical.setPos(jet.position());
        chemical.setDeltaMovement(jet.getDeltaMovement());
        return chemical;
    }

    public static void touch(ChemicalSprayerProjectileEntity jet, Entity target) {
        ChemicalEntity chemical = asChemical(jet);
        if (chemical != null) {
            ((ChemicalEntityAccessor) chemical).createntm$affect(target, 1);
        }
    }

    public static void land(ChemicalSprayerProjectileEntity jet, BlockHitResult hit) {
        ChemicalEntity chemical = jet.level() instanceof ServerLevel level && jet.mayInteract(level, hit.getBlockPos()) ? asChemical(jet) : null;
        if (chemical != null) {
            ((ChemicalEntityAccessor) chemical).createntm$impact(hit);
        }
    }

    /** A gas reaches those around the jet, less and less. */
    public static void drift(ChemicalSprayerProjectileEntity jet) {
        if (jet.stack.isEmpty() || jet.tickCount % 2 != 0) {
            return;
        }
        ChemicalStyle style = ChemicalEntity.getStyleFromType(NTMFluidProperties.kindOf(jet.stack.getFluid()));
        if (style != ChemicalStyle.GAS && style != ChemicalStyle.GASFLAME) {
            return;
        }
        ChemicalEntity chemical = asChemical(jet);
        double strength = 1 - jet.tickCount / LIFE;
        if (chemical == null || strength <= 0) {
            return;
        }
        for (Entity target : jet.level().getEntities(jet.getOwner(), jet.getBoundingBox().inflate(CLOUD * strength))) {
            if (target != jet && target instanceof LivingEntity) {
                ((ChemicalEntityAccessor) chemical).createntm$affect(target, strength);
            }
        }
    }
}
