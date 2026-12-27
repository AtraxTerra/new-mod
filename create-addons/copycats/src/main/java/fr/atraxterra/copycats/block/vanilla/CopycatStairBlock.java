package fr.atraxterra.copycats.block.vanilla;

import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.block.CopycatLogic;
import fr.atraxterra.copycats.block.CopycatVerticalStairsBlock;
import fr.atraxterra.copycats.geometry.Geometries;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Stairs. The pieces they are cut into come from Create: Connected by Lysine (AGPL-3.0)
 */
public class CopycatStairBlock extends StairBlock implements Copycat {
    private final Geometries geometries = new Geometries(state -> {
        final Turn turn = Turn.facing(state.getValue(FACING), state.getValue(HALF) == Half.TOP);
        final StairsShape shape = state.getValue(SHAPE);
        return Geometry.of(new Part(0, Pieces.stairs(shape), CopycatVerticalStairsBlock.stairs(shape)).turned(turn));
    });

    public CopycatStairBlock(final Properties properties) {
        super(Blocks.GOLD_BLOCK.defaultBlockState(), properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CopycatBlock.EMISSIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CopycatBlock.EMISSIVE);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
        final InteractionResult result = CopycatLogic.useWithoutItem(this, state, level, pos, player, hit);
        return result == InteractionResult.PASS ? super.useWithoutItem(state, level, pos, player, hit) : result;
    }

    /**
     * The stairs of vanilla only swap left and right when they are mirrored from back to front
     */
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }

        return state.setValue(FACING, mirror.mirror(state.getValue(FACING))).setValue(SHAPE, switch (state.getValue(SHAPE)) {
            case STRAIGHT -> StairsShape.STRAIGHT;
            case INNER_LEFT -> StairsShape.INNER_RIGHT;
            case INNER_RIGHT -> StairsShape.INNER_LEFT;
            case OUTER_LEFT -> StairsShape.OUTER_RIGHT;
            case OUTER_RIGHT -> StairsShape.OUTER_LEFT;
        });
    }

    @Override
    public Geometry geometry(final BlockState state) {
        return this.geometries.of(state);
    }

    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hit) {
        return CopycatLogic.useItemOn(this, stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity placer, final ItemStack stack) {
        CopycatLogic.setPlacedBy(level, pos, state, placer);
    }

    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        CopycatLogic.playerWillDestroy(level, pos, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double distance) {
        CopycatLogic.fallOn(level, pos, entity, distance);
    }

    @Override
    protected float getDestroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
        return CopycatLogic.destroyProgress(state, player, level, pos);
    }
}
