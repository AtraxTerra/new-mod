package fr.atraxterra.createntm.mixin.vehicle;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper.AssemblyTransform;
import fr.atraxterra.createntm.engine.RigidMachines;
import fr.atraxterra.createntm.network.NetworkTurns;
import fr.atraxterra.createntm.network.Networks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;

/** The vehicles of Create: Aeronautics take blocks and put them back in the same way as a contraption. Only there with Sable. */
@Mixin(value = SubLevelAssemblyHelper.class, remap = false)
public abstract class SubLevelAssemblyMixin {
    @WrapMethod(method = "moveBlocks")
    private static void createntm$moveWhole(ServerLevel level, AssemblyTransform transform, Iterable<BlockPos> blocks, Operation<Void> original) {
        blocks.forEach(block -> RigidMachines.takeApart(level, block));
        RigidMachines.whileMoving(() -> {
            original.call(level, transform, blocks);
            RigidMachines.moved(transform.getLevel(), blocks, transform::apply);
            if (Networks.PRESENT) {
                NetworkTurns.moved(transform.getLevel(), blocks, transform::apply, transform.getRotation());
            }
        });
    }
}
