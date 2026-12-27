package fr.atraxterra.copycats.registry;

import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import fr.atraxterra.copycats.Copycats;
import fr.atraxterra.copycats.block.CopycatBeamBlock;
import fr.atraxterra.copycats.block.CopycatBoardBlock;
import fr.atraxterra.copycats.block.CopycatByteBlock;
import fr.atraxterra.copycats.block.CopycatBytePanelBlock;
import fr.atraxterra.copycats.block.CopycatFullBlock;
import fr.atraxterra.copycats.block.CopycatHalfLayerBlock;
import fr.atraxterra.copycats.block.CopycatHalfPanelBlock;
import fr.atraxterra.copycats.block.CopycatLayerBlock;
import fr.atraxterra.copycats.block.CopycatSideHalfLayerBlock;
import fr.atraxterra.copycats.block.CopycatSlabBlock;
import fr.atraxterra.copycats.block.CopycatSliceBlock;
import fr.atraxterra.copycats.block.CopycatSlopeBlock;
import fr.atraxterra.copycats.block.CopycatSlopeLayerBlock;
import fr.atraxterra.copycats.block.CopycatVerticalSliceBlock;
import fr.atraxterra.copycats.block.CopycatVerticalSlopeBlock;
import fr.atraxterra.copycats.block.CopycatVerticalStairsBlock;
import fr.atraxterra.copycats.block.CopycatVerticalStepBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatFenceBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatFenceGateBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatStairBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatTrapdoorBlock;
import fr.atraxterra.copycats.block.vanilla.CopycatWallBlock;
import fr.atraxterra.copycats.item.BoardStructureItem;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class CopycatBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Copycats.ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Copycats.ID);

    // in the order of the creative tab
    public static final DeferredBlock<CopycatFullBlock> BLOCK = register("copycat_block", CopycatFullBlock::new);
    public static final DeferredBlock<CopycatSlabBlock> SLAB = register("copycat_slab", CopycatSlabBlock::new);
    public static final DeferredBlock<CopycatStairBlock> STAIRS = register("copycat_stairs", CopycatStairBlock::new);
    public static final DeferredBlock<CopycatVerticalStairsBlock> VERTICAL_STAIRS = register("copycat_vertical_stairs", CopycatVerticalStairsBlock::new);
    public static final DeferredBlock<CopycatSlopeBlock> SLOPE = register("copycat_slope", CopycatSlopeBlock::new);
    public static final DeferredBlock<CopycatVerticalSlopeBlock> VERTICAL_SLOPE = register("copycat_vertical_slope", CopycatVerticalSlopeBlock::new);
    public static final DeferredBlock<CopycatSlopeLayerBlock> SLOPE_LAYER = register("copycat_slope_layer", CopycatSlopeLayerBlock::new);
    public static final DeferredBlock<CopycatBeamBlock> BEAM = register("copycat_beam", CopycatBeamBlock::new);
    public static final DeferredBlock<CopycatVerticalStepBlock> VERTICAL_STEP = register("copycat_vertical_step", CopycatVerticalStepBlock::new);
    public static final DeferredBlock<CopycatSliceBlock> SLICE = register("copycat_slice", properties -> new CopycatSliceBlock(properties, false));
    public static final DeferredBlock<CopycatVerticalSliceBlock> VERTICAL_SLICE = register("copycat_vertical_slice", CopycatVerticalSliceBlock::new);
    public static final DeferredBlock<CopycatSliceBlock> CORNER_SLICE = register("copycat_corner_slice", properties -> new CopycatSliceBlock(properties, true));
    public static final DeferredBlock<CopycatByteBlock> BYTE = register("copycat_byte", CopycatByteBlock::new);
    public static final DeferredBlock<CopycatBytePanelBlock> BYTE_PANEL = register("copycat_byte_panel", CopycatBytePanelBlock::new);
    public static final DeferredBlock<CopycatHalfPanelBlock> HALF_PANEL = register("copycat_half_panel", CopycatHalfPanelBlock::new);
    public static final DeferredBlock<CopycatBoardBlock> BOARD = register("copycat_board", CopycatBoardBlock::new);
    public static final DeferredBlock<CopycatLayerBlock> LAYER = register("copycat_layer", CopycatLayerBlock::new);
    public static final DeferredBlock<CopycatHalfLayerBlock> HALF_LAYER = register("copycat_half_layer", CopycatHalfLayerBlock::new);
    public static final DeferredBlock<CopycatSideHalfLayerBlock> STACKED_HALF_LAYER = register("copycat_stacked_half_layer", properties -> new CopycatSideHalfLayerBlock(properties, true));
    public static final DeferredBlock<CopycatSideHalfLayerBlock> VERTICAL_HALF_LAYER = register("copycat_vertical_half_layer", properties -> new CopycatSideHalfLayerBlock(properties, false));
    public static final DeferredBlock<CopycatFenceBlock> FENCE = register("copycat_fence", CopycatFenceBlock::new);
    public static final DeferredBlock<CopycatFenceGateBlock> FENCE_GATE = register("copycat_fence_gate", CopycatFenceGateBlock::new);
    public static final DeferredBlock<CopycatWallBlock> WALL = register("copycat_wall", CopycatWallBlock::new);
    public static final DeferredBlock<CopycatTrapdoorBlock> TRAPDOOR = register("copycat_trapdoor", CopycatTrapdoorBlock::new);

    // both place several boards
    public static final DeferredItem<BoardStructureItem> BOX = ITEMS.registerItem("copycat_box", properties -> new BoardStructureItem(BOARD.get(), properties, (side, looking) -> true));
    public static final DeferredItem<BoardStructureItem> CATWALK = ITEMS.registerItem("copycat_catwalk", properties -> new BoardStructureItem(BOARD.get(), properties,
            (side, looking) -> side == Direction.DOWN || side.getAxis().isHorizontal() && side.getAxis() != looking.getAxis()));

    /**
     * Like the copycat panel of Create
     */
    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().mapColor(MapColor.NONE).isValidSpawn(Blocks::never).emissiveRendering(CopycatBlock::hasEmissiveLighting);
    }

    private static <T extends Block> DeferredBlock<T> register(final String name, final Function<BlockBehaviour.Properties, T> factory) {
        final DeferredBlock<T> block = BLOCKS.registerBlock(name, factory, CopycatBlocks::properties);
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }
}
