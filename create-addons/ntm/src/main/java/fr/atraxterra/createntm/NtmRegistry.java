package fr.atraxterra.createntm;

import com.hbm.api.conveyor.ConveyorInputHandler;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.redstoneoverradio.RadioControlHandler;
import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import com.zurrtum.create.api.registry.SimpleRegistry;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.zurrtum.create.foundation.block.IBE;
import fr.atraxterra.createntm.arm.MachineArmType;
import fr.atraxterra.createntm.conveyor.BeltDoor;
import fr.atraxterra.createntm.display.ReadingsDisplaySource;
import fr.atraxterra.createntm.energy.AlternatorBlock;
import fr.atraxterra.createntm.energy.AlternatorBlockEntity;
import fr.atraxterra.createntm.energy.ElectricMotorBlock;
import fr.atraxterra.createntm.energy.ElectricMotorBlockEntity;
import fr.atraxterra.createntm.engine.TankStorage;
import fr.atraxterra.createntm.heat.BurnerHeat;
import fr.atraxterra.createntm.heat.HeatPorts;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The two machines of this mod, and what NTM finds on them and on the burner of Create. */
public final class NtmRegistry {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateNtm.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateNtm.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateNtm.ID);
    private static final DeferredRegister<DisplaySource> SOURCES = DeferredRegister.create(CreateRegistryKeys.DISPLAY_SOURCE, CreateNtm.ID);
    private static final DeferredRegister<MountedFluidStorageType<?>> MOUNTED_FLUIDS =
        DeferredRegister.create(CreateRegistryKeys.MOUNTED_FLUID_STORAGE_TYPE, CreateNtm.ID);
    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistryKeys.ARM_INTERACTION_POINT_TYPE, CreateNtm.ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, CreateNtm.ID);

    public static final DeferredBlock<ElectricMotorBlock> ELECTRIC_MOTOR =
        BLOCKS.registerBlock("electric_motor", ElectricMotorBlock::new, NtmRegistry::casing);
    public static final DeferredBlock<AlternatorBlock> ALTERNATOR =
        BLOCKS.registerBlock("alternator", AlternatorBlock::new, NtmRegistry::casing);
    public static final DeferredItem<BlockItem> ELECTRIC_MOTOR_ITEM = ITEMS.registerSimpleBlockItem(ELECTRIC_MOTOR);
    public static final DeferredItem<BlockItem> ALTERNATOR_ITEM = ITEMS.registerSimpleBlockItem(ALTERNATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricMotorBlockEntity>> ELECTRIC_MOTOR_ENTITY =
        ENTITIES.register("electric_motor", () -> new BlockEntityType<>(ElectricMotorBlockEntity::new, Set.of(ELECTRIC_MOTOR.get())));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlternatorBlockEntity>> ALTERNATOR_ENTITY =
        ENTITIES.register("alternator", () -> new BlockEntityType<>(AlternatorBlockEntity::new, Set.of(ALTERNATOR.get())));

    public static final DeferredHolder<DisplaySource, ReadingsDisplaySource> READINGS = SOURCES.register("readings", ReadingsDisplaySource::new);

    public static final DeferredHolder<MountedFluidStorageType<?>, TankStorage.Type> MOUNTED_TANK = MOUNTED_FLUIDS.register("tank", TankStorage.Type::new);
    /** The barrels and tanks of NTM which work on a contraption. */
    private static final TagKey<Block> TANKS = TagKey.create(Registries.BLOCK, CreateNtm.id("mounted_tanks"));

    private NtmRegistry() {
    }

    private static BlockBehaviour.Properties casing() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2.5F, 8.0F).sound(SoundType.METAL).noOcclusion()
            .requiresCorrectToolForDrops();
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        ATTACHMENTS.register("burner_heat", () -> BurnerHeat.TYPE);
        ATTACHMENTS.register(bus);
        SOURCES.register(bus);
        MOUNTED_FLUIDS.register(bus);
        ARM_POINTS.register("machine", MachineArmType::new);
        ARM_POINTS.register(bus);
        bus.addListener(RegisterCapabilitiesEvent.class, NtmRegistry::capabilities);
        bus.addListener(BuildCreativeModeTabContentsEvent.class, NtmRegistry::creativeTab);
    }

    /** In the tab of Create, after its creative motor. */
    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().identifier().equals(Identifier.fromNamespaceAndPath("create", "base"))) {
            ItemStack before = new ItemStack(AllItems.CREATIVE_MOTOR);
            for (DeferredItem<BlockItem> item : List.of(ALTERNATOR_ITEM, ELECTRIC_MOTOR_ITEM)) {
                event.insertAfter(before, new ItemStack(item.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
    }

    /** What Create asks of its addons once everything is registered. */
    static void setUp() {
        MountedFluidStorageType.REGISTRY.registerProvider(SimpleRegistry.Provider.forBlockTag(TANKS, MOUNTED_TANK.get()));
        // Create sorted its own list before this mod came
        ArmInteractionPointType.register();
        BlockStressValues.CAPACITIES.register(ELECTRIC_MOTOR.get(), () -> NtmConfig.get(NtmConfig.STRESS_PER_RPM));
        BlockStressValues.setGeneratorSpeed(ELECTRIC_MOTOR.get(), ElectricMotorBlockEntity.MAX_SPEED, true);
        BlockStressValues.IMPACTS.register(ALTERNATOR.get(), () -> NtmConfig.get(NtmConfig.STRESS_PER_RPM));
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(he("energy_receiver"), ELECTRIC_MOTOR_ENTITY.get(), (motor, side) -> motor.plugs(side) ? motor : null);
        event.registerBlockEntity(he("energy_provider"), ALTERNATOR_ENTITY.get(), (alternator, side) -> alternator.plugs(side) ? alternator : null);
        BlockCapability<RadioControlHandler, Direction> orders = ntm("ror_interactive", RadioControlHandler.class);
        event.registerBlockEntity(ReadingsDisplaySource.READINGS, ELECTRIC_MOTOR_ENTITY.get(), (motor, side) -> motor);
        event.registerBlockEntity(ReadingsDisplaySource.READINGS, ALTERNATOR_ENTITY.get(), (alternator, side) -> alternator);
        event.registerBlockEntity(orders, ELECTRIC_MOTOR_ENTITY.get(), (motor, side) -> motor);
        event.registerBlockEntity(HeatPorts.HEAT, AllBlockEntityTypes.HEATER, (burner, side) -> burner.getData(BurnerHeat.TYPE));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ELECTRIC_MOTOR_ENTITY.get(), (motor, side) -> motor.plugs(side) ? motor.fe : null);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ALTERNATOR_ENTITY.get(), (alternator, side) -> alternator.plugs(side) ? alternator.fe : null);
        // Every block of Create and of its addons which a belt may feed is known by its behaviour
        event.registerBlock(
            ntm("enterable", ConveyorInputHandler.class), (level, pos, state, entity, side) -> BeltDoor.of(entity),
            BuiltInRegistries.BLOCK.stream().filter(block -> block instanceof IBE<?>).toArray(Block[]::new)
        );
    }

    private static BlockCapability<EnergyHandler, Direction> he(String path) {
        return ntm(path, EnergyHandler.class);
    }

    /** The plugs of NTM, by name: asking for a capability which is already there gives the same one. */
    private static <T> BlockCapability<T, Direction> ntm(String path, Class<T> type) {
        return BlockCapability.create(Identifier.fromNamespaceAndPath("hbm", path), type, Direction.class);
    }
}
