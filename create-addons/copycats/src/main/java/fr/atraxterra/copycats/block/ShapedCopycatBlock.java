package fr.atraxterra.copycats.block;

import com.zurrtum.create.api.contraption.transformable.TransformableBlock;
import com.zurrtum.create.content.contraptions.StructureTransform;
import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import com.zurrtum.create.content.decoration.copycat.WaterloggedCopycatBlock;
import fr.atraxterra.copycats.geometry.Box;
import fr.atraxterra.copycats.geometry.Geometries;
import fr.atraxterra.copycats.geometry.Geometry;
import fr.atraxterra.copycats.geometry.Part;
import fr.atraxterra.copycats.geometry.Turn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.stream.Collectors.groupingBy;

/**
 * A copycat with a shape of its own, which vanilla has no block for
 */
public abstract class ShapedCopycatBlock extends WaterloggedCopycatBlock implements Copycat, TransformableBlock {
    private final Geometries geometries = new Geometries(this::shape);
    /**
     * The states by what they look like. Blocks can also be turned while the terrain is generated, on other threads
     */
    private volatile @Nullable Map<Set<List<Integer>>, List<BlockState>> lookalikes;

    protected ShapedCopycatBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(EMISSIVE, false));
    }

    protected abstract Geometry shape(BlockState state);

    /**
     * The state for a block which is placed where there was none of its kind
     *
     * @param point where the player clicked, in pixels from the corner of the new block, just inside of it
     */
    protected abstract BlockState place(BlockPlaceContext context, Vec3 point);

    /**
     * The state with one more item of the block, null if there is no room for it where the player clicked
     *
     * @param point where the player clicked, in pixels, just outside of the clicked side
     */
    protected @Nullable BlockState grow(final BlockState state, final BlockPlaceContext context, final Vec3 point) {
        return null;
    }

    @Override
    public Geometry geometry(final BlockState state) {
        return this.geometries.of(state);
    }

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final VoxelShape shape = this.geometry(state).shape();
        // only commands make a block without any part. It can still be removed
        return shape.isEmpty() ? Shapes.block() : shape;
    }

    @Override
    protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.geometry(state).shape();
    }

    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    @Override
    public boolean canConnectTexturesToward(final BlockAndLightGetter level, final BlockPos from, final BlockPos to, final BlockState state) {
        return true;
    }

    // placing

    private static Vec3 point(final BlockPlaceContext context) {
        final BlockPos pos = context.getClickedPos();
        return context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ()).scale(16).add(context.getClickedFace().getUnitVec3().scale(0.1));
    }

    private @Nullable BlockState grown(final BlockState state, final BlockPlaceContext context) {
        final Vec3 point = point(context);
        final boolean inside = Box.FULL.contains(point.x, point.y, point.z);
        return inside && state.is(this) ? this.grow(state, context, point) : null;
    }

    /**
     * Whether there is something of the block at a point
     */
    protected final boolean isFilled(final BlockState state, final Vec3 point) {
        return this.geometry(state).parts().stream().flatMap(part -> part.boxes().stream()).anyMatch(box -> box.contains(point.x, point.y, point.z));
    }

    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        return context.getItemInHand().is(this.asItem()) && this.grown(state, context) != null;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState there = context.getLevel().getBlockState(context.getClickedPos());

        if (there.is(this)) {
            return this.grown(there, context);
        }

        final Vec3 point = point(context);
        final Vec3 inside = new Vec3(Math.clamp(point.x, 0.1, 15.9), Math.clamp(point.y, 0.1, 15.9), Math.clamp(point.z, 0.1, 15.9));
        return this.withWater(this.place(context, inside), context);
    }

    /**
     * The upper half when one clicks below a block or on the upper half of its side
     */
    protected static Half half(final BlockPlaceContext context, final Vec3 point) {
        final Direction face = context.getClickedFace();
        return face == Direction.DOWN || face != Direction.UP && point.y > 8 ? Half.TOP : Half.BOTTOM;
    }

    /**
     * The side of a horizontal corner, by the direction which stands for it: the south for the south east, and so on clockwise
     */
    protected static Direction corner(final Vec3 point) {
        if (point.z > 8) {
            return point.x > 8 ? Direction.SOUTH : Direction.WEST;
        }

        return point.x > 8 ? Direction.EAST : Direction.NORTH;
    }

    @Override
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        final List<ItemStack> drops = super.getDrops(state, params);
        drops.stream().filter(stack -> stack.is(this.asItem())).forEach(stack -> stack.setCount(stack.getCount() * this.itemCount(state)));
        return drops;
    }

    // turning

    /**
     * The block after a turn. If there is no state for what it would look like, it stays as it is
     */
    public BlockState turned(final BlockState state, final Turn turn) {
        if (turn.equals(Turn.NONE)) {
            return state;
        }

        final Set<List<Integer>> corners = this.geometry(state).corners(turn);
        BlockState guess = state;

        for (final Property<?> property : state.getProperties()) {
            guess = turned(guess, property, turn);
        }

        if (this.geometry(guess).corners(Turn.NONE).equals(corners)) {
            return guess;
        }

        Map<Set<List<Integer>>, List<BlockState>> lookalikes = this.lookalikes;

        if (lookalikes == null) {
            lookalikes = this.getStateDefinition().getPossibleStates().stream()
                    .filter(other -> other == Geometries.dry(other))
                    .collect(groupingBy(other -> this.geometry(other).corners(Turn.NONE)));
            this.lookalikes = lookalikes;
        }

        BlockState best = null;
        long most = -1;

        for (final BlockState other : lookalikes.getOrDefault(corners, List.of())) {
            final BlockState turned = guess;
            final long same = other.getProperties().stream().filter(property -> other.getValue(property).equals(turned.getValue(property))).count();

            if (same > most) {
                most = same;
                best = other;
            }
        }

        return best == null ? state : best.setValue(WATERLOGGED, state.getValue(WATERLOGGED)).setValue(EMISSIVE, state.getValue(EMISSIVE));
    }

    private static <T extends Comparable<T>> BlockState turned(final BlockState state, final Property<T> property, final Turn turn) {
        final Object turned = switch (state.getValue(property)) {
            case final Direction side -> turn.apply(side);
            case final Axis axis -> turn.apply(axis.getPositive()).getAxis();
            case final Half half when turn.apply(Direction.UP) == Direction.DOWN -> half == Half.TOP ? Half.BOTTOM : Half.TOP;
            case final Object other -> other;
        };

        for (final T value : property.getPossibleValues()) {
            if (value.equals(turned)) {
                return state.setValue(property, value);
            }
        }

        return state;
    }

    @Override
    public int[] slotsBefore(final BlockState state, final Turn turn) {
        final int[] origins = new int[this.slots().size()];
        final boolean[] known = new boolean[origins.length], used = new boolean[origins.length];
        final Geometry before = this.geometry(this.turned(state, turn.inverse()));

        for (final Part part : this.geometry(state).parts()) {
            for (final Part old : before.parts()) {
                if (!used[old.slot()] && !known[part.slot()] && old.turned(turn).corners().equals(part.corners())) {
                    origins[part.slot()] = old.slot();
                    known[part.slot()] = used[old.slot()] = true;
                }
            }
        }

        // the parts which the block does not have get the rest
        int next = 0;

        for (int slot = 0; slot < origins.length; slot++) {
            if (!known[slot]) {
                while (used[next]) {
                    next++;
                }

                origins[slot] = next++;
            }
        }

        return origins;
    }

    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return this.turned(state, Turn.of(rotation));
    }

    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return this.turned(state, Turn.of(mirror));
    }

    @Override
    public BlockState transform(final BlockState state, final StructureTransform transform) {
        return this.turned(state, Turn.of(transform));
    }

    // what the copycats of Create would do with a single material

    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hit) {
        return CopycatLogic.useItemOn(this, stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
        return CopycatLogic.useWithoutItem(this, state, level, pos, player, hit);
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
    public float getDestroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
        return CopycatLogic.destroyProgress(state, player, level, pos);
    }

    @Override
    public InteractionResult onWrenched(final BlockState state, final UseOnContext context) {
        return Copycat.super.onWrenched(state, context);
    }

    @Override
    public InteractionResult onSneakWrenched(final BlockState state, final UseOnContext context) {
        return Copycat.super.onSneakWrenched(state, context);
    }

    @Override
    public Class<CopycatBlockEntity> getBlockEntityClass() {
        return Copycat.super.getBlockEntityClass();
    }

    @Override
    public BlockEntityType<? extends CopycatBlockEntity> getBlockEntityType() {
        return Copycat.super.getBlockEntityType();
    }

    @Override
    public SoundType getSoundGroup(final LevelReader level, final BlockPos pos) {
        return Copycat.super.getSoundGroup(level, pos);
    }

    @Override
    public float getSlipperiness(final LevelReader level, final BlockPos pos) {
        return Copycat.super.getSlipperiness(level, pos);
    }

    @Override
    public float getResistance(final BlockGetter level, final BlockPos pos) {
        return Copycat.super.getResistance(level, pos);
    }

    @Override
    public BlockState getEnchantmentPowerProvider(final Level level, final BlockPos pos) {
        return Copycat.super.getEnchantmentPowerProvider(level, pos);
    }

    @Override
    public int getLightEmission(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Copycat.super.getLightEmission(state, level, pos);
    }

    @Override
    public BlockState getAppearance(final BlockState state, final BlockAndLightGetter level, final BlockPos pos, final Direction side, final @Nullable BlockState queryState, final @Nullable BlockPos queryPos) {
        return Copycat.super.getAppearance(state, level, pos, side, queryState, queryPos);
    }
}
