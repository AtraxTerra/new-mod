package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.behaviour_compatibility.harvester_behaviour;

import net.minecraft.world.phys.Vec3;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zurrtum.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.zurrtum.create.content.contraptions.behaviour.MovementContext;
import dev.ryanhcode.sable.ActiveSableCompanion;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.create.behavior_compatibility.harvester_block_entity.DummyMovementContext;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HarvesterMovementBehaviour.class)
public class HarvesterMovementBehaviourMixin {

    @SuppressWarnings("ResultOfMethodCallIgnored")
    @WrapMethod(method = "visitNewPosition")
    public void sable$checkAllPositions(final MovementContext context, final BlockPos pos, final Operation<Void> original) {
        if (context instanceof DummyMovementContext) {
            original.call(context, pos);
            return;
        }

        final ActiveSableCompanion helper = Sable.HELPER;
        helper.runIncludingSubLevels(context.world, Vec3.atCenterOf(pos), true, helper.getContaining(context.contraption.entity), (sublevel, blockPos) -> {
            original.call(context, blockPos);
            return null;
        });
    }
}
