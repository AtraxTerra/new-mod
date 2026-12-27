package com.aesefficio.interiors.content.block.chair;

import java.util.Locale;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import static com.aesefficio.interiors.content.block.chair.ChairBlock.ArmrestConfiguration.BOTH;
import static com.aesefficio.interiors.content.block.chair.ChairBlock.ArmrestConfiguration.DEFAULT;
import static com.aesefficio.interiors.content.block.chair.ChairBlock.ArmrestConfiguration.LEFT;
import static com.aesefficio.interiors.content.block.chair.ChairBlock.ArmrestConfiguration.NONE;
import static com.aesefficio.interiors.content.block.chair.ChairBlock.ArmrestConfiguration.RIGHT;

/**
 * Entities which fall on a chair bounce or sit down like on Create's seats, see
 * {@link com.zurrtum.create.content.contraptions.actors.seat.SeatBlock#onEntityMovement}.
 */
public abstract class ChairBlock extends DirectionalSeatBlock {
	public static final EnumProperty<ArmrestConfiguration> ARMRESTS = EnumProperty.create("armrests", ArmrestConfiguration.class);
	public static final BooleanProperty CROPPED_BACK = BooleanProperty.create("cropped_back");

	public ChairBlock(DyeColor color, Properties properties) {
		super(color, properties);
		registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false).setValue(ARMRESTS, DEFAULT).setValue(CROPPED_BACK, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(ARMRESTS).add(CROPPED_BACK));
	}

	public abstract Map<Direction, VoxelShape> shapes();

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		Level world = context.getLevel();
		BlockPos pos = context.getClickedPos();

		Vec3 clickPos = Vec3.atCenterOf(pos).subtract(context.getClickLocation());

		state = switch(state.getValue(FACING)) {
			case NORTH -> clickPos.x > 0 ? toggleLeft(state) : toggleRight(state);
			case SOUTH -> clickPos.x < 0 ? toggleLeft(state) : toggleRight(state);
			case WEST -> clickPos.z < 0 ? toggleLeft(state) : toggleRight(state);
			case EAST -> clickPos.z > 0 ? toggleLeft(state) : toggleRight(state);
			default -> state;
		};

		if(!world.isClientSide()) {
			world.setBlock(pos, state, Block.UPDATE_ALL);
		}

		return InteractionResult.SUCCESS;
	}

	private BlockState toggleBackCrop(BlockState state) {
		return state.cycle(CROPPED_BACK);
	}

	private BlockState toggleLeft(BlockState state) {
		return state.setValue(ARMRESTS, switch(state.getValue(ARMRESTS)) {
			case BOTH -> RIGHT;
			case NONE -> LEFT;
			case LEFT -> NONE;
			case RIGHT -> BOTH;
		});
	}

	private BlockState toggleRight(BlockState state) {
		return state.setValue(ARMRESTS, switch(state.getValue(ARMRESTS)) {
			case BOTH -> LEFT;
			case NONE -> RIGHT;
			case LEFT -> BOTH;
			case RIGHT -> NONE;
		});
	}

	@Override
	public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
		Level world = context.getLevel();
		BlockPos pos = context.getClickedPos();

		if(!world.isClientSide()) {
			world.setBlock(pos, toggleBackCrop(state), Block.UPDATE_ALL);
		}

		return InteractionResult.SUCCESS;
	}

	/**
	 * An armrest on one side is on the other one in a mirror.
	 */
	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		BlockState mirrored = super.mirror(state, mirror);
		if(mirror == Mirror.NONE) return mirrored;

		return mirrored.setValue(ARMRESTS, switch(state.getValue(ARMRESTS)) {
			case LEFT -> RIGHT;
			case RIGHT -> LEFT;
			case BOTH -> BOTH;
			case NONE -> NONE;
		});
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return shapes().get(state.getValue(FACING));
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return getShape(state, level, pos, context);
	}

	public enum ArmrestConfiguration implements StringRepresentable {
		BOTH, NONE, LEFT, RIGHT;

		public static final ArmrestConfiguration DEFAULT = BOTH;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

}
