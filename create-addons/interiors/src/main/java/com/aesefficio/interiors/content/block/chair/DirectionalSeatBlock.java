package com.aesefficio.interiors.content.block.chair;

import java.util.function.Function;

import com.zurrtum.create.AllItemTags;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.api.entity.FakePlayerHandler;
import com.zurrtum.create.content.contraptions.actors.seat.SeatBlock;
import com.zurrtum.create.content.equipment.wrench.IWrenchable;
import com.zurrtum.create.foundation.utility.BlockHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class DirectionalSeatBlock extends SeatBlock implements IWrenchable {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	/**
	 * The same seat in another colour. Seats without colours, those of kelp, stay what they are.
	 */
	private Function<DyeColor, Block> otherColors = color -> this;

	public DirectionalSeatBlock(DyeColor color, Properties properties) {
		super(color, properties);
	}

	public void setOtherColors(Function<DyeColor, Block> otherColors) {
		this.otherColors = otherColors;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return withWater(this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()), context);
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(FACING));
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
										  InteractionHand hand, BlockHitResult hitResult) {
		if (stack.is(AllItems.WRENCH)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}

		// Create's seat would turn into another seat of Create
		if (!player.isShiftKeyDown() && !FakePlayerHandler.has(player)) {
			DyeColor dye = AllItemTags.getDyeColor(stack);
			if (dye != null && dye != this.color) {
				if (!level.isClientSide()) {
					level.setBlockAndUpdate(pos, BlockHelper.copyProperties(state, otherColors.apply(dye).defaultBlockState()));
				}
				return InteractionResult.SUCCESS;
			}
		}

		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}

	@Override
	public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
		return InteractionResult.PASS;
	}
}
