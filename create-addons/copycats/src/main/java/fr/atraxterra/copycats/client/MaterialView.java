package fr.atraxterra.copycats.client;

import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.content.decoration.palettes.ConnectedPillarBlock;
import fr.atraxterra.copycats.block.Surroundings;
import fr.atraxterra.copycats.block.Surroundings.Place;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/**
 * The level as a part of a copycat would see it if it was a whole block of its material: around it are only
 * the materials of the parts it goes on with. This is what connects the textures of the parts, whatever the material does for that.
 */
final class MaterialView implements BlockAndTintGetter {
    private final BlockAndTintGetter level;
    private final Surroundings around;
    private final Place part;
    private final BlockPos pos;
    /**
     * The blocks in the cube around the part, looked up when they are asked for: most materials never do
     */
    private final @Nullable BlockState[] neighbours = new BlockState[27];
    private final BlockState material;

    MaterialView(final BlockAndTintGetter level, final Surroundings around, final Place part) {
        this.level = level;
        this.around = around;
        this.part = part;
        this.pos = part.pos();
        this.material = this.connected(part.material());
    }

    BlockState material() {
        return this.material;
    }

    /**
     * The pillars of Create keep in their state where they are connected
     */
    private BlockState connected(final BlockState material) {
        if (!(material.getBlock() instanceof ConnectedPillarBlock)) {
            return material;
        }

        BlockState connected = material;

        for (final Direction side : Iterate.directions) {
            if (side.getAxis() != material.getValue(ConnectedPillarBlock.AXIS)) {
                final Place next = this.part.connects() ? this.around.beyond(this.part, side) : null;
                connected = ConnectedPillarBlock.setConnection(connected, side, next != null && next.material().is(material.getBlock()));
            }
        }

        return connected;
    }

    private static BlockState wellConnected(final BlockState material) {
        BlockState connected = material;

        if (material.getBlock() instanceof ConnectedPillarBlock) {
            for (final Direction side : Iterate.directions) {
                if (side.getAxis() != material.getValue(ConnectedPillarBlock.AXIS)) {
                    connected = ConnectedPillarBlock.setConnection(connected, side, true);
                }
            }
        }

        return connected;
    }

    @Override
    public BlockState getBlockState(final BlockPos at) {
        final int x = at.getX() - this.pos.getX(), y = at.getY() - this.pos.getY(), z = at.getZ() - this.pos.getZ();

        if (x == 0 && y == 0 && z == 0) {
            return this.material;
        }

        if (!this.part.connects() || Math.abs(x) > 1 || Math.abs(y) > 1 || Math.abs(z) > 1) {
            return Blocks.AIR.defaultBlockState();
        }

        final int index = (x + 1) * 9 + (y + 1) * 3 + z + 1;
        BlockState known = this.neighbours[index];

        if (known == null) {
            final Place place = this.around.reach(this.part, x, y, z);
            known = place == null ? Blocks.AIR.defaultBlockState() : wellConnected(place.material());
            this.neighbours[index] = known;
        }

        return known;
    }

    @Override
    public FluidState getFluidState(final BlockPos at) {
        return this.getBlockState(at).getFluidState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(final BlockPos at) {
        return null;
    }

    @Override
    public CardinalLighting cardinalLighting() {
        return this.level.cardinalLighting();
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.level.getLightEngine();
    }

    @Override
    public int getBlockTint(final BlockPos at, final ColorResolver color) {
        return this.level.getBlockTint(at, color);
    }

    @Override
    public int getHeight() {
        return this.level.getHeight();
    }

    @Override
    public int getMinY() {
        return this.level.getMinY();
    }
}
