package fr.atraxterra.copycats.client;

import com.zurrtum.create.client.infrastructure.model.WrapperBlockStateModel;
import fr.atraxterra.copycats.block.Surroundings;
import fr.atraxterra.copycats.block.Surroundings.Place;
import fr.atraxterra.copycats.entity.CopycatMaterials;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Piece;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The models of the materials of a copycat, cut like its parts
 */
public class CopycatShapeModel extends WrapperBlockStateModel {
    /**
     * How many colors of a material can be used. They are numbered one material after the other
     */
    static final int TINTS = 4;

    private final BlockState state;

    /**
     * @param unbaked a whole block of the material of an empty copycat
     */
    public CopycatShapeModel(final BlockState state, final UnbakedRoot unbaked) {
        super(state, unbaked);
        this.state = state;
    }

    private static BlockStateModel modelOf(final BlockState material) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(material);
    }

    @Override
    public void addPartsWithInfo(final BlockAndTintGetter level, final BlockPos pos, final BlockState state, final RandomSource random, final List<BlockStateModelPart> parts) {
        final Surroundings around = new Surroundings(level, pos, state);

        for (final Place place : around.at(pos)) {
            final MaterialView view = new MaterialView(level, around, place);
            final BlockState material = view.material();
            final List<BlockStateModelPart> whole = new ArrayList<>();
            // each part shows the variant the block would have here
            random.setSeed(material.getSeed(pos));
            modelOf(material).collectParts(view, pos, material, random, whole);

            if (whole.isEmpty()) {
                continue;
            }

            final Map<Direction, Boolean> hidden = new EnumMap<>(Direction.class);

            for (final Direction side : Direction.values()) {
                hidden.put(side, around.isHidden(place, side));
            }

            for (final BlockStateModelPart part : whole) {
                parts.add(cut(part, place, hidden, material.emissiveRendering()));
            }
        }
    }

    private static CutPart cut(final BlockStateModelPart whole, final Place place, final Map<Direction, Boolean> hidden, final boolean glowing) {
        final QuadCollection.Builder quads = new QuadCollection.Builder();

        for (final Direction side : Direction.values()) {
            for (final BakedQuad quad : whole.getQuads(side)) {
                cut(quad, side, place, hidden, glowing, quads);
            }
        }

        for (final BakedQuad quad : whole.getQuads(null)) {
            cut(quad, null, place, hidden, glowing, quads);
        }

        return new CutPart(quads.build(), whole);
    }

    /**
     * @param cullFace the side of the block it is on, null if it is always visible
     */
    private static void cut(final BakedQuad quad, final @Nullable Direction cullFace, final Place place, final Map<Direction, Boolean> hidden, final boolean glowing, final QuadCollection.Builder quads) {
        final BakedQuad.MaterialInfo info = info(quad.materialInfo(), place.part().slot(), glowing);

        for (final Piece piece : place.part().pieces()) {
            for (final BakedQuad cut : QuadCutter.cut(quad, piece, info)) {
                final Direction side = quad.direction();
                final Float depth = depth(cut, side);

                if (cullFace == null || depth == null) {
                    quads.addUnculledFace(cut);
                } else if (hidden.get(side) && Math.abs(depth - place.part().edge(side)) < 0.01F) {
                    // another part is in front of it
                    continue;
                } else if (cullFace == side && Math.abs(depth - Part.border(side)) < 0.01F) {
                    quads.addCulledFace(side, cut);
                } else {
                    quads.addUnculledFace(cut);
                }
            }
        }
    }

    /**
     * @return where a side is along the axis of a direction, in pixels, null if it is not parallel to the sides of a block
     */
    private static @Nullable Float depth(final BakedQuad quad, final Direction side) {
        final float depth = depth(quad.position(0), side);

        for (int i = 1; i < BakedQuad.VERTEX_COUNT; i++) {
            if (Math.abs(depth(quad.position(i), side) - depth) > 0.01F) {
                return null;
            }
        }

        return depth;
    }

    private static float depth(final Vector3fc position, final Direction side) {
        return 16 * switch (side.getAxis()) {
            case X -> position.x();
            case Y -> position.y();
            case Z -> position.z();
        };
    }

    private static BakedQuad.MaterialInfo info(final BakedQuad.MaterialInfo info, final int slot, final boolean glowing) {
        final boolean tinted = info.isTinted() && info.tintIndex() < TINTS;

        if (!glowing && (!tinted || slot == 0)) {
            return info;
        }

        return new BakedQuad.MaterialInfo(info.sprite(), info.layer(), info.itemRenderType(), tinted ? slot * TINTS + info.tintIndex() : info.tintIndex(), info.shade(),
                glowing ? LightEngine.MAX_LEVEL : info.lightEmission(), info.ambientOcclusion());
    }

    // particles and what the game wants to know before drawing

    @Override
    public boolean needUpdateTerrainParticle() {
        return true;
    }

    @Override
    public Material.Baked particleMaterialWithInfo(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        return this.particleMaterial(level, pos, state);
    }

    @Override
    public Material.Baked particleMaterial(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        final BlockState material = CopycatMaterials.main(level, pos);
        return material.isAir() ? this.particleMaterial() : modelOf(material).particleMaterial(level, pos, material);
    }

    @Override
    public int materialFlags(final BlockAndTintGetter level, final BlockPos pos, final BlockState state) {
        int flags = 0;

        for (final Place place : new Surroundings(level, pos, state).at(pos)) {
            flags |= modelOf(place.material()).materialFlags(level, pos, place.material());
        }

        return flags;
    }

    /**
     * Without a level, it is an empty copycat
     */
    @Override
    public void collectParts(final RandomSource random, final List<BlockStateModelPart> parts) {
        this.addPartsWithInfo(BlockAndTintGetter.EMPTY, BlockPos.ZERO, this.state, random, parts);
    }

    /**
     * The cut sides, for the rest the same as the part they come from
     */
    private record CutPart(QuadCollection quads, BlockStateModelPart whole) implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(final @Nullable Direction side) {
            return this.quads.getQuads(side);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return this.whole.useAmbientOcclusion();
        }

        @Override
        public TriState ambientOcclusion() {
            return this.whole.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.whole.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.quads.materialFlags();
        }
    }
}
