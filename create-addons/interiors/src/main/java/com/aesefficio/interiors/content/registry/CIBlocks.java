package com.aesefficio.interiors.content.registry;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import com.aesefficio.interiors.CreateInteriors;
import com.aesefficio.interiors.content.block.CushionBlock;
import com.aesefficio.interiors.content.block.WallMountedTable;
import com.aesefficio.interiors.content.block.chair.BigChairBlock;
import com.aesefficio.interiors.content.block.chair.BigSeatMovementBehaviour;
import com.aesefficio.interiors.content.block.chair.DirectionalSeatBlock;
import com.aesefficio.interiors.content.block.chair.FloorChairBlock;
import com.zurrtum.create.AllDisplaySources;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.content.contraptions.actors.seat.SeatInteractionBehaviour;
import com.zurrtum.create.content.contraptions.actors.seat.SeatMovementBehaviour;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CIBlocks {
	/**
	 * What entities keep of their speed when they fall on something soft, like on Create's seats.
	 */
	private static final float BOUNCE = 0.66f;

	private static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(CreateInteriors.ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateInteriors.ID);

	public static final DeferredBlock<Block> SEATWOOD_PLANKS =
			block("seatwood_planks", Block::new, DyeColor.ORANGE, false);

	public static final DeferredBlock<WallMountedTable> WALL_MOUNTED_TABLE =
			block("wall_mounted_table", WallMountedTable::new, DyeColor.ORANGE, false);

	public static final Map<DyeColor, DeferredBlock<FloorChairBlock>> FLOOR_CHAIRS = dyed(color ->
			block(color.getSerializedName() + "_floor_chair", p -> new FloorChairBlock(color, p), color, true));

	public static final Map<DyeColor, DeferredBlock<BigChairBlock>> CHAIRS = dyed(color ->
			block(color.getSerializedName() + "_chair", p -> new BigChairBlock(color, p), color, true));

	public static final DeferredBlock<BigChairBlock> KELP_CHAIR =
			block("kelp_chair", p -> new BigChairBlock(DyeColor.BLACK, p), DyeColor.BLACK, true);

	public static final DeferredBlock<FloorChairBlock> KELP_FLOOR_CHAIR =
			block("kelp_floor_chair", p -> new FloorChairBlock(DyeColor.BLACK, p), DyeColor.BLACK, true);

	public static final DeferredBlock<DirectionalSeatBlock> KELP_SEAT =
			block("kelp_seat", p -> new DirectionalSeatBlock(DyeColor.BLACK, p), DyeColor.BLACK, true);

	public static final Map<DyeColor, DeferredBlock<CushionBlock>> CUSHION_BLOCKS = dyed(color ->
			block(color.getSerializedName() + "_cushion", CushionBlock::new, color, true));

	public static void register(IEventBus modBus) {
		REGISTER.register(modBus);
		ITEMS.register(modBus);
	}

	/**
	 * What Create has to know about the blocks, once they are registered.
	 */
	public static void registerBehaviours() {
		SeatMovementBehaviour seat = new SeatMovementBehaviour();
		BigSeatMovementBehaviour bigSeat = new BigSeatMovementBehaviour();
		SeatInteractionBehaviour interaction = new SeatInteractionBehaviour();

		FLOOR_CHAIRS.values().forEach(chair -> {
			chair.get().setOtherColors(color -> FLOOR_CHAIRS.get(color).get());
			seat(chair.get(), seat, interaction);
			DisplaySource.BY_BLOCK.add(chair.get(), AllDisplaySources.ENTITY_NAME);
		});
		CHAIRS.values().forEach(chair -> {
			chair.get().setOtherColors(color -> CHAIRS.get(color).get());
			seat(chair.get(), bigSeat, interaction);
			DisplaySource.BY_BLOCK.add(chair.get(), AllDisplaySources.ENTITY_NAME);
		});
		seat(KELP_CHAIR.get(), bigSeat, interaction);
		seat(KELP_FLOOR_CHAIR.get(), seat, interaction);
		seat(KELP_SEAT.get(), seat, interaction);
		DisplaySource.BY_BLOCK.add(KELP_SEAT.get(), AllDisplaySources.ENTITY_NAME);
	}

	/**
	 * The items of the blocks, in the order of the creative tab.
	 */
	public static Collection<DeferredHolder<Item, ? extends Item>> items() {
		return ITEMS.getEntries();
	}

	private static void seat(Block block, MovementBehaviour movement, MovingInteractionBehaviour interaction) {
		MovementBehaviour.REGISTRY.register(block, movement);
		MovingInteractionBehaviour.REGISTRY.register(block, interaction);
	}

	private static <T extends Block> DeferredBlock<T> block(String name, Function<BlockBehaviour.Properties, T> factory, DyeColor mapColor, boolean soft) {
		DeferredBlock<T> block = REGISTER.registerBlock(name, factory, () -> {
			BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(mapColor.getMapColor());
			return soft ? properties.bounceRestitution(BOUNCE) : properties;
		});
		ITEMS.registerSimpleBlockItem(block);
		return block;
	}

	private static <T extends Block> Map<DyeColor, DeferredBlock<T>> dyed(Function<DyeColor, DeferredBlock<T>> factory) {
		Map<DyeColor, DeferredBlock<T>> blocks = new EnumMap<>(DyeColor.class);
		for(DyeColor color : DyeColor.values()) {
			blocks.put(color, factory.apply(color));
		}
		return blocks;
	}
}
