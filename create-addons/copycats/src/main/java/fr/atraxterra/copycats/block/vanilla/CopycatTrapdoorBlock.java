package fr.atraxterra.copycats.block.vanilla;

import com.zurrtum.create.api.contraption.transformable.TransformableBlock;
import com.zurrtum.create.content.contraptions.StructureTransform;
import com.zurrtum.create.content.decoration.copycat.CopycatBlock;
import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.block.CopycatLogic;
import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometries;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Pieces;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A trapdoor which opens by hand and by redstone
 */
public class CopycatTrapdoorBlock extends TrapDoorBlock implements Copycat, TransformableBlock {
    private final Geometries geometries = new Geometries(state -> {
        final Direction front = state.getValue(OPEN) ? state.getValue(FACING) : state.getValue(HALF) == Half.TOP ? Direction.DOWN : Direction.UP;
        final Box box = Box.FULL.slab(front.getOpposite(), 3);
        return Geometry.of(new Part(0, Pieces.framed(box, front), List.of(box)));
    });

    public CopycatTrapdoorBlock(final Properties properties) {
        super(BlockSetType.COPPER, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CopycatBlock.EMISSIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CopycatBlock.EMISSIVE);
    }

    /**
     * Upside down, a trapdoor is at the other end of the block. On its side it stays as it is: it would have to open
     */
    @Override
    public BlockState transform(final BlockState state, final StructureTransform transform) {
        final Turn turn = Turn.of(transform);
        final Direction up = turn.apply(Direction.UP);

        if (up.getAxis().isHorizontal()) {
            return state;
        }

        final BlockState turned = state.setValue(FACING, turn.apply(state.getValue(FACING)));
        return up == Direction.DOWN ? turned.cycle(HALF) : turned;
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
