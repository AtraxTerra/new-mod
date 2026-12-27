package fr.atraxterra.copycats.client;

import fr.atraxterra.copycats.entity.CopycatMaterials;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A color of one of the materials of a copycat, like the green of grass
 */
record CopycatTint(BlockColors colors, int slot, int index) implements BlockTintSource {
    private static final int WHITE = -1;

    static List<BlockTintSource> all(final BlockColors colors, final int slots) {
        return IntStream.range(0, slots * CopycatShapeModel.TINTS).<BlockTintSource>mapToObj(i -> new CopycatTint(colors, i / CopycatShapeModel.TINTS, i % CopycatShapeModel.TINTS)).toList();
    }

    private @Nullable BlockState material(final BlockAndTintGetter level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof final CopycatMaterials materials && this.slot < materials.count() ? materials.material(this.slot) : null;
    }

    private @Nullable BlockTintSource source(final @Nullable BlockState material) {
        if (material == null) {
            return null;
        }

        final List<BlockTintSource> sources = this.colors.getTintSources(material);
        return this.index < sources.size() ? sources.get(this.index) : null;
    }

    @Override
    public int color(final BlockState state) {
        return WHITE;
    }

    @Override
    public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
        final BlockState material = this.material(level, pos);
        final BlockTintSource source = this.source(material);
        return source == null ? WHITE : source.colorInWorld(material, level, pos);
    }

    @Override
    public int colorAsTerrainParticle(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
        // the particles are the ones of the first material, whatever its slot is
        final BlockState material = CopycatMaterials.main(level, pos);
        final BlockTintSource source = this.source(material);
        return source == null ? WHITE : source.colorAsTerrainParticle(material, level, pos);
    }
}
