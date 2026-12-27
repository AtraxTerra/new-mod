package com.aesefficio.interiors;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class Utils {
	/**
	 * The shape for each horizontal direction, from the one which faces north.
	 */
	public static Map<Direction, VoxelShape> rotatedShapes(VoxelShape north) {
		Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
		VoxelShape shape = north;
		Direction direction = Direction.NORTH;
		for(int i = 0; i < 4; i++) {
			shapes.put(direction, shape);
			shape = rotateClockwise(shape);
			direction = direction.getClockWise();
		}
		return shapes;
	}

	private static VoxelShape rotateClockwise(VoxelShape shape) {
		VoxelShape[] buffer = { Shapes.empty() };
		shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
				buffer[0] = Shapes.or(buffer[0], Shapes.create(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX)));
		return buffer[0];
	}
}
