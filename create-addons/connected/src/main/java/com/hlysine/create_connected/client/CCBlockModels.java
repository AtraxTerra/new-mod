package com.hlysine.create_connected.client;

import com.hlysine.create_connected.client.fluidvessel.FluidVesselModel;
import com.hlysine.create_connected.client.itemsilo.ItemSiloCTBehaviour;
import com.zurrtum.create.client.AllCasings;
import com.zurrtum.create.client.AllModels;
import com.zurrtum.create.client.AllSpriteShifts;
import com.zurrtum.create.client.content.decoration.encasing.EncasedCTBehaviour;
import com.zurrtum.create.client.foundation.block.connected.CTSpriteShiftEntry;
import com.zurrtum.create.client.infrastructure.model.BracketedKineticBlockModel;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.hlysine.create_connected.registries.CCBlocks.*;

/**
 * Blocks whose textures join the ones of the blocks around them, or whose model depends on their block entity.
 */
public final class CCBlockModels {

    private CCBlockModels() {
    }

    public static void register() {
        casing(PARALLEL_GEARBOX.get(), AllSpriteShifts.ANDESITE_CASING);
        casing(ANDESITE_ENCASED_CROSS_CONNECTOR.get(), AllSpriteShifts.ANDESITE_CASING);
        casing(BRASS_ENCASED_CROSS_CONNECTOR.get(), AllSpriteShifts.BRASS_CASING);
        casing(BRASS_GEARBOX.get(), AllSpriteShifts.BRASS_CASING);

        AllModels.register(SHEAR_PIN.get(), BracketedKineticBlockModel::new);
        AllModels.register(ITEM_SILO.get(), CTModel.of(new ItemSiloCTBehaviour()));
        AllModels.register(FLUID_VESSEL.get(), FluidVesselModel::standard);
        AllModels.register(CREATIVE_FLUID_VESSEL.get(), FluidVesselModel::creative);
    }

    /**
     * The two sides of the block across its axis look like casing.
     */
    private static void casing(Block block, CTSpriteShiftEntry casing) {
        AllModels.register(block, CTModel.of(new EncasedCTBehaviour(casing)));
        AllCasings.make(block, casing, (state, face) -> face.getAxis() == state.getValue(BlockStateProperties.AXIS));
    }
}
