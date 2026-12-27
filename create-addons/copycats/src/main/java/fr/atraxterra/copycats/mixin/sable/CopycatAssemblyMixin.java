package fr.atraxterra.copycats.mixin.sable;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import fr.atraxterra.copycats.block.ShapedCopycatBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatFenceBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatFenceGateBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatStairBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatTrapdoorBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatWallBlock;
import fr.atraxterra.copycats.entity.MaterialsBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Sable turns the blocks of a structure which lands in another direction, but not what is in their block entities.
 * Only used when Sable is there
 */
@Mixin({ShapedCopycatBlock.class, CopycatStairBlock.class, CopycatFenceBlock.class, CopycatWallBlock.class, CopycatFenceGateBlock.class, CopycatTrapdoorBlock.class})
public abstract class CopycatAssemblyMixin implements BlockSubLevelAssemblyListener {
    @Override
    public void afterMove(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos) {
        // the other blocks might not be there yet
    }

    @Override
    public void afterAllMoved(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos, final SubLevelAssemblyHelper.AssemblyTransform transform) {
        if (resultingLevel.getBlockEntity(newPos) instanceof final MaterialsBlockEntity materials) {
            materials.applyStructureRotation(Mirror.NONE, transform.getRotation());
        }
    }
}
