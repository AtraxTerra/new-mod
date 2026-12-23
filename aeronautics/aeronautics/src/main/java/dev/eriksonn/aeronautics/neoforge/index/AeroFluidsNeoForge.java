package dev.eriksonn.aeronautics.neoforge.index;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroSoundEvents;
import dev.eriksonn.aeronautics.neoforge.content.fluids.levitite.LevititeBlendFluidType;
import dev.eriksonn.aeronautics.neoforge.content.fluids.levitite.LevititeBlendNeoForge;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.BlockEntry;
import dev.simulated_team.simulated.registrate.core.ItemEntry;
import dev.simulated_team.simulated.registrate.core.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class AeroFluidsNeoForge {
	private static final SimulatedRegistrate REGISTRATE = Aeronautics.getRegistrate();

	public static final RegistryEntry<FluidType, FluidType> LEVITITE_BLEND_TYPE = REGISTRATE.simple("levitite_blend", NeoForgeRegistries.Keys.FLUID_TYPES,
			() -> new LevititeBlendFluidType(FluidType.Properties.create()
					.descriptionId("fluid.aeronautics.levitite_blend")
					.viscosity(1500)
					.density(1400)
					.motionScale(-7 / 3000f)
					.canSwim(false)
					.sound(SoundActions.BUCKET_EMPTY, AeroSoundEvents.LEVITITE_BLEND_EMPTY.event())
					.sound(SoundActions.BUCKET_FILL, AeroSoundEvents.LEVITITE_BLEND_FILL.event())));

	public static final RegistryEntry<Fluid, LevititeBlendNeoForge> LEVITITE_BLEND = REGISTRATE.simple("levitite_blend", Registries.FLUID,
			() -> new LevititeBlendNeoForge(properties()));

	public static final RegistryEntry<Fluid, BaseFlowingFluid.Flowing> FLOWING_LEVITITE_BLEND = REGISTRATE.simple("flowing_levitite_blend", Registries.FLUID,
			() -> new BaseFlowingFluid.Flowing(properties()));

	public static final BlockEntry<LiquidBlock> LEVITITE_BLEND_BLOCK = REGISTRATE.block("levitite_blend", p -> new LiquidBlock(LEVITITE_BLEND.get(), p))
			.initialProperties(() -> Blocks.WATER)
			.register();

	public static final ItemEntry<BucketItem> LEVITITE_BLEND_BUCKET = REGISTRATE.item("levitite_blend_bucket", p -> new BucketItem(LEVITITE_BLEND.get(), p))
			.properties(p -> p.craftRemainder(Items.BUCKET).stacksTo(1))
			.register();

	private static BaseFlowingFluid.Properties properties() {
		return new BaseFlowingFluid.Properties(LEVITITE_BLEND_TYPE, LEVITITE_BLEND, FLOWING_LEVITITE_BLEND)
				.bucket(LEVITITE_BLEND_BUCKET)
				.block(LEVITITE_BLEND_BLOCK)
				.levelDecreasePerBlock(2)
				.tickRate(25)
				.slopeFindDistance(3)
				.explosionResistance(100f);
	}

	public static void registerFluidInteractions() {
		FluidInteractionRegistry.addInteraction(NeoForgeMod.LAVA_TYPE.value(), new FluidInteractionRegistry.InteractionInformation(LEVITITE_BLEND_TYPE.get(),
				fluidState -> fluidState.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.CALCITE.defaultBlockState()));
	}

	public static void init() {
	}
}
