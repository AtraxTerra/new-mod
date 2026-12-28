package fr.atraxterra.createntm.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zurrtum.create.catnip.levelWrappers.SchematicLevel;
import com.zurrtum.create.content.schematics.SchematicPrinter;
import com.zurrtum.create.content.schematics.SchematicPrinter.PlacementPredicate;
import fr.atraxterra.createntm.engine.RigidMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** A machine of NTM in a plan is one thing to place, where there is room for all of it. */
@Mixin(SchematicPrinter.class)
public abstract class SchematicPrinterMixin {
    @Shadow
    private SchematicLevel blockReader;

    @ModifyReturnValue(method = "shouldPlaceBlock", at = @At("RETURN"))
    private boolean createntm$wholeMachines(boolean place, Level world, PlacementPredicate predicate, BlockPos pos) {
        BlockState state = place ? this.blockReader.getBlockState(pos) : null;
        return place && !RigidMachines.isLoose(state)
            && RigidMachines.hasRoom(world, pos, state, (cell, there) -> predicate.shouldPlace(cell, state, null, there, null, true));
    }
}
