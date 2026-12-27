package com.aesefficio.interiors.content.block.chair;

import java.util.Map;

import com.aesefficio.interiors.Utils;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BigChairBlock extends ChairBlock {
	/**
	 * How much higher than on a seat of Create one sits.
	 */
	public static final double RAISED_BY = 0.34;

	private static final Map<Direction, VoxelShape> SHAPES =
			Utils.rotatedShapes(Shapes.or(Block.box(0, 5, 0, 16, 13, 16), Block.box(0, 0, 4, 16, 5, 12)));

	public BigChairBlock(DyeColor color, Properties properties) {
		super(color, properties);
	}

	@Override
	public Map<Direction, VoxelShape> shapes() {
		return SHAPES;
	}
}
