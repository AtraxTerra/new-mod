package com.hlysine.create_connected.client.fluidvessel;

import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlock;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.catnip.data.Iterate;
import com.zurrtum.create.client.AllSpriteShifts;
import com.zurrtum.create.client.foundation.block.connected.ConnectedTextureBehaviour;
import com.zurrtum.create.client.foundation.model.SimpleModelPart;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Connects the textures of a vessel, and leaves out the faces between its parts.
 */
public class FluidVesselModel extends CTModel {

    private static final FluidVesselCTBehaviour STANDARD = new FluidVesselCTBehaviour(
            AllSpriteShifts.FLUID_TANK, AllSpriteShifts.FLUID_TANK_TOP, AllSpriteShifts.FLUID_TANK_INNER);
    private static final FluidVesselCTBehaviour CREATIVE = new FluidVesselCTBehaviour(
            AllSpriteShifts.CREATIVE_FLUID_TANK, AllSpriteShifts.CREATIVE_CASING, AllSpriteShifts.CREATIVE_CASING);

    private FluidVesselModel(BlockState state, UnbakedRoot unbaked, ConnectedTextureBehaviour behaviour) {
        super(state, unbaked, behaviour);
    }

    public static UnbakedRoot standard(BlockState state, UnbakedRoot unbaked) {
        return new FluidVesselModel(state, unbaked, STANDARD);
    }

    public static UnbakedRoot creative(BlockState state, UnbakedRoot unbaked) {
        return new FluidVesselModel(state, unbaked, CREATIVE);
    }

    @Override
    public void addPartsWithInfo(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        int[] indices = createCTData(world, pos, state);
        Axis axis = state.getValue(FluidVesselBlock.AXIS);
        boolean[] culled = new boolean[6];
        for (Direction d : Iterate.directions)
            culled[d.get3DDataValue()] = d.getAxis() != axis && ConnectivityHandler.isConnected(world, pos, pos.relative(d));

        List<BlockStateModelPart> modelParts = new ObjectArrayList<>();
        model.collectParts(random, modelParts);
        for (BlockStateModelPart part : modelParts) {
            QuadCollection.Builder builder = new QuadCollection.Builder();
            for (BakedQuad quad : part.getQuads(null))
                builder.addUnculledFace(replaceQuad(state, random, indices[quad.direction().get3DDataValue()], quad));
            for (Direction d : Iterate.directions) {
                if (culled[d.get3DDataValue()])
                    continue;
                for (BakedQuad quad : part.getQuads(d))
                    builder.addCulledFace(d, replaceQuad(state, random, indices[quad.direction().get3DDataValue()], quad));
            }
            parts.add(new SimpleModelPart(builder.build(), part.useAmbientOcclusion(), part.particleMaterial()));
        }
    }
}
