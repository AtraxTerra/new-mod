package fr.atraxterra.copycats.block;

import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A whole block
 */
public class CopycatFullBlock extends ShapedCopycatBlock {
    public CopycatFullBlock(final Properties properties) {
        super(properties);
    }

    @Override
    protected Geometry shape(final BlockState state) {
        return Geometry.of(Part.FULL);
    }

    @Override
    protected BlockState place(final BlockPlaceContext context, final Vec3 point) {
        return this.defaultBlockState();
    }
}
