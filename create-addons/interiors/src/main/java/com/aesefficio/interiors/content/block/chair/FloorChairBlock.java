package com.aesefficio.interiors.content.block.chair;

import java.util.Map;

import com.aesefficio.interiors.Utils;
import com.zurrtum.create.AllShapes;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FloorChairBlock extends ChairBlock {
	private static final Map<Direction, VoxelShape> SHAPES = Utils.rotatedShapes(AllShapes.SEAT);

	public FloorChairBlock(DyeColor color, Properties properties) {
		super(color, properties);
	}

	@Override
	public Map<Direction, VoxelShape> shapes() {
		return SHAPES;
	}
}
