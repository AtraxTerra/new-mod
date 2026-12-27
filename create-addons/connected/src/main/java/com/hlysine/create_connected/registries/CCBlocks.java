package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.compat.Mods;
import com.hlysine.create_connected.compat.SimCompatRegistry;
import com.hlysine.create_connected.config.CStress;
import com.hlysine.create_connected.config.FeatureCategory;
import com.hlysine.create_connected.config.FeatureToggle;
import com.hlysine.create_connected.content.WrenchableBlock;
import com.hlysine.create_connected.content.brake.BrakeBlock;
import com.hlysine.create_connected.content.brasschute.BrassChuteBlock;
import com.hlysine.create_connected.content.brassgearbox.BrassGearboxBlock;
import com.hlysine.create_connected.content.centrifugalclutch.CentrifugalClutchBlock;
import com.hlysine.create_connected.content.chaincogwheel.ChainCogwheelBlock;
import com.hlysine.create_connected.content.crankwheel.CrankWheelBlock;
import com.hlysine.create_connected.content.crankwheel.CrankWheelItem;
import com.hlysine.create_connected.content.crossconnector.CrossConnectorBlock;
import com.hlysine.create_connected.content.crossconnector.EncasedCrossConnectorBlock;
import com.hlysine.create_connected.content.dashboard.DashboardBlock;
import com.hlysine.create_connected.content.fluidvessel.FluidVesselBlock;
import com.hlysine.create_connected.content.fluidvessel.FluidVesselItem;
import com.hlysine.create_connected.content.freewheelclutch.FreewheelClutchBlock;
import com.hlysine.create_connected.content.inventoryaccessport.InventoryAccessPortBlock;
import com.hlysine.create_connected.content.inventorybridge.InventoryBridgeBlock;
import com.hlysine.create_connected.content.invertedclutch.InvertedClutchBlock;
import com.hlysine.create_connected.content.invertedgearshift.InvertedGearshiftBlock;
import com.hlysine.create_connected.content.itemsilo.ItemSiloBlock;
import com.hlysine.create_connected.content.itemsilo.ItemSiloItem;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlock;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlockItem;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeBlock;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeBlockItem;
import com.hlysine.create_connected.content.kineticbridge.KineticBridgeDestinationBlock;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedAnalogLeverBlock;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedButtonBlock;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedLeverBlock;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedTransmitterItem;
import com.hlysine.create_connected.content.overstressclutch.OverstressClutchBlock;
import com.hlysine.create_connected.content.parallelgearbox.ParallelGearboxBlock;
import com.hlysine.create_connected.content.sequencedpulsegenerator.SequencedPulseGeneratorBlock;
import com.hlysine.create_connected.content.shearpin.ShearPinBlock;
import com.hlysine.create_connected.content.sixwaygearbox.SixWayGearboxBlock;
import com.hlysine.create_connected.registrate.BlockEntry;
import com.hlysine.create_connected.registrate.Registrate;
import com.hlysine.create_connected.registrate.SharedProperties;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.decoration.encasing.EncasingRegistry;
import com.zurrtum.create.content.fluids.tank.FluidTankMovementBehavior;
import com.zurrtum.create.content.logistics.chute.ChuteItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.HashMap;
import java.util.Map;

import static com.hlysine.create_connected.registrate.Registrate.displaySource;
import static com.hlysine.create_connected.registrate.Registrate.displayTarget;
import static com.hlysine.create_connected.registrate.Registrate.mountedFluidStorage;
import static com.hlysine.create_connected.registrate.Registrate.mountedItemStorage;

public class CCBlocks {
    private static final Registrate REGISTRATE = CreateConnected.getRegistrate();

    public static final BlockEntry<ChainCogwheelBlock> ENCASED_CHAIN_COGWHEEL =
            REGISTRATE.block("encased_chain_cogwheel", ChainCogwheelBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
                    .transform(CStress.setNoImpact())
                    .transform(FeatureToggle.register(FeatureCategory.KINETIC))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<CrankWheelBlock.Small> CRANK_WHEEL = REGISTRATE.block("crank_wheel", CrankWheelBlock.Small::new)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(CStress.setCapacity(8.0))
            .onRegister(BlockStressValues.setGeneratorSpeed(32))
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item(CrankWheelItem::new)
            .build()
            .register();

    public static final BlockEntry<CrankWheelBlock.Large> LARGE_CRANK_WHEEL = REGISTRATE.block("large_crank_wheel", CrankWheelBlock.Large::new)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(CStress.setCapacity(8.0))
            .onRegister(BlockStressValues.setGeneratorSpeed(32))
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item(CrankWheelItem::new)
            .build()
            .register();

    public static final BlockEntry<ParallelGearboxBlock> PARALLEL_GEARBOX = REGISTRATE.block("parallel_gearbox", ParallelGearboxBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.pushReaction(PushReaction.PUSH_ONLY).noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();

    public static final BlockEntry<SixWayGearboxBlock> SIX_WAY_GEARBOX = REGISTRATE.block("six_way_gearbox", SixWayGearboxBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.pushReaction(PushReaction.PUSH_ONLY).noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();

    public static final BlockEntry<CrossConnectorBlock> CROSS_CONNECTOR = REGISTRATE.block("cross_connector", CrossConnectorBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();


    public static final BlockEntry<EncasedCrossConnectorBlock> ANDESITE_ENCASED_CROSS_CONNECTOR =
            REGISTRATE.block("andesite_encased_cross_connector", p -> new EncasedCrossConnectorBlock(p, () -> AllBlocks.ANDESITE_CASING))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
                    .onRegister(b -> EncasingRegistry.addVariant(CCBlocks.CROSS_CONNECTOR.get(), b))
                    .transform(FeatureToggle.registerDependent(CCBlocks.CROSS_CONNECTOR, FeatureCategory.KINETIC))
                    .simpleItem()
                    .register();

    public static final BlockEntry<EncasedCrossConnectorBlock> BRASS_ENCASED_CROSS_CONNECTOR =
            REGISTRATE.block("brass_encased_cross_connector", p -> new EncasedCrossConnectorBlock(p, () -> AllBlocks.BRASS_CASING))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
                    .onRegister(b -> EncasingRegistry.addVariant(CCBlocks.CROSS_CONNECTOR.get(), b))
                    .transform(FeatureToggle.registerDependent(CCBlocks.CROSS_CONNECTOR, FeatureCategory.KINETIC))
                    .simpleItem()
                    .register();


    public static final BlockEntry<OverstressClutchBlock> OVERSTRESS_CLUTCH = REGISTRATE.block("overstress_clutch", OverstressClutchBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();


    public static final BlockEntry<ShearPinBlock> SHEAR_PIN = REGISTRATE.block("shear_pin", ShearPinBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL).forceSolidOn())
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .simpleItem()
            .register();

    public static final BlockEntry<InvertedClutchBlock> INVERTED_CLUTCH = REGISTRATE.block("inverted_clutch", InvertedClutchBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();

    public static final BlockEntry<InvertedGearshiftBlock> INVERTED_GEARSHIFT = REGISTRATE.block("inverted_gearshift", InvertedGearshiftBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();


    public static final BlockEntry<CentrifugalClutchBlock> CENTRIFUGAL_CLUTCH = REGISTRATE.block("centrifugal_clutch", CentrifugalClutchBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();


    public static final BlockEntry<FreewheelClutchBlock> FREEWHEEL_CLUTCH = REGISTRATE.block("freewheel_clutch", FreewheelClutchBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();


    public static final BlockEntry<KineticBridgeBlock> KINETIC_BRIDGE = REGISTRATE.block("kinetic_bridge", KineticBridgeBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .onRegister(b -> BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
                if (!(state.getBlock() instanceof KineticBridgeBlock))
                    return BlockMovementChecks.CheckResult.PASS;
                if (state.getValue(KineticBridgeBlock.FACING) != direction)
                    return BlockMovementChecks.CheckResult.PASS;
                return BlockMovementChecks.CheckResult.SUCCESS;
            }))
            .onRegister(b -> BlockMovementChecks.registerBrittleCheck(state -> {
                if (!(state.getBlock() instanceof KineticBridgeBlock))
                    return BlockMovementChecks.CheckResult.PASS;
                return BlockMovementChecks.CheckResult.SUCCESS;
            }))
            .item(KineticBridgeBlockItem::new)
            .build()
            .register();


    public static final BlockEntry<KineticBridgeDestinationBlock> KINETIC_BRIDGE_DESTINATION = REGISTRATE.block("kinetic_bridge_destination", KineticBridgeDestinationBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
            .transform(FeatureToggle.registerDependent(CCBlocks.KINETIC_BRIDGE, FeatureCategory.KINETIC))
            .onRegister(b -> BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
                if (!(state.getBlock() instanceof KineticBridgeDestinationBlock))
                    return BlockMovementChecks.CheckResult.PASS;
                if (state.getValue(KineticBridgeDestinationBlock.FACING).getOpposite() != direction)
                    return BlockMovementChecks.CheckResult.PASS;
                return BlockMovementChecks.CheckResult.SUCCESS;
            }))
            .register();

    public static final BlockEntry<BrassGearboxBlock> BRASS_GEARBOX = REGISTRATE.block("brass_gearbox", BrassGearboxBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.pushReaction(PushReaction.PUSH_ONLY).noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
            .transform(CStress.setNoImpact())
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();

    public static final BlockEntry<BrakeBlock> BRAKE = REGISTRATE.block("brake", BrakeBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
            .transform(CStress.setNoImpact()) // active stress is a separate config
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .item()
            .build()
            .register();

    public static final BlockEntry<KineticBatteryBlock> KINETIC_BATTERY = REGISTRATE.block("kinetic_battery", KineticBatteryBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
            .transform(CStress.setCapacity(32.0))
            .transform(CStress.setImpact(64.0))
            .transform(FeatureToggle.register(FeatureCategory.KINETIC))
            .transform(displaySource(() -> CCDisplaySources.KINETIC_BATTERY))
            .item(KineticBatteryBlockItem::new)
            .properties(p -> p.component(CCDataComponents.KINETIC_BATTERY_CHARGE, 0.0))
            .build()
            .register();

    public static final BlockEntry<SequencedPulseGeneratorBlock> SEQUENCED_PULSE_GENERATOR =
            REGISTRATE.block("sequenced_pulse_generator", SequencedPulseGeneratorBlock::new)
                    .initialProperties(() -> Blocks.REPEATER)
                    .transform(FeatureToggle.register(FeatureCategory.REDSTONE))
                    .simpleItem()
                    .register();

    public static final Map<BlockSetType, BlockEntry<LinkedButtonBlock>> LINKED_BUTTONS = new HashMap<>();

    static {
        BlockSetType.values().forEach(type -> {
            // only the ones of vanilla: the models of this mod are made for them
            if (type.name().contains(":")) return;
            Block button = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(type.name() + "_button"));
            if (!(button instanceof ButtonBlock buttonBlock)) return;
            LINKED_BUTTONS.put(type, REGISTRATE
                    .block("linked_" + type.name() + "_button", properties -> new LinkedButtonBlock(properties, buttonBlock))
                    .initialProperties(() -> buttonBlock)
                    .transform(LinkedTransmitterItem.register())
                    .register());
        });
    }

    public static final BlockEntry<LinkedLeverBlock> LINKED_LEVER = REGISTRATE
            .block("linked_lever", properties -> new LinkedLeverBlock(properties, (LeverBlock) Blocks.LEVER))
            .initialProperties(() -> Blocks.LEVER)
            .transform(LinkedTransmitterItem.register())
            .register();

    public static final BlockEntry<LinkedAnalogLeverBlock> LINKED_ANALOG_LEVER = REGISTRATE
            .block("linked_analog_lever", properties -> new LinkedAnalogLeverBlock(properties, () -> AllBlocks.ANALOG_LEVER))
            .initialProperties(() -> Blocks.LEVER)
            .transform(LinkedTransmitterItem.register())
            .register();

    public static final BlockEntry<WrenchableBlock> EMPTY_FAN_CATALYST = REGISTRATE.block("empty_fan_catalyst", WrenchableBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)
            )
            .transform(FeatureToggle.register(FeatureCategory.LOGISTICS))
            .item()
            .build()
            .register();

    public static final BlockEntry<WrenchableBlock> FAN_BLASTING_CATALYST = fanCatalyst("fan_blasting_catalyst", 10);
    public static final BlockEntry<WrenchableBlock> FAN_SMOKING_CATALYST = fanCatalyst("fan_smoking_catalyst", 10);
    public static final BlockEntry<WrenchableBlock> FAN_SPLASHING_CATALYST = fanCatalyst("fan_splashing_catalyst", 0);
    public static final BlockEntry<WrenchableBlock> FAN_HAUNTING_CATALYST = fanCatalyst("fan_haunting_catalyst", 5);

    private static BlockEntry<WrenchableBlock> fanCatalyst(String name, int light) {
        return REGISTRATE.block(name, WrenchableBlock::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p
                        .mapColor(MapColor.TERRACOTTA_YELLOW)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .lightLevel(s -> light)
                        .isRedstoneConductor((state, level, pos) -> false)
                )
                .transform(FeatureToggle.registerDependent(CCBlocks.EMPTY_FAN_CATALYST))
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<ItemSiloBlock> ITEM_SILO = REGISTRATE.block("item_silo", ItemSiloBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK)
                    .explosionResistance(1200))
            .transform(FeatureToggle.register(FeatureCategory.LOGISTICS))
            .transform(mountedItemStorage(() -> CCMountedStorageTypes.SILO))
            .onRegister(b -> BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
                if (state.getBlock() instanceof ItemSiloBlock)
                    return BlockMovementChecks.CheckResult.of(ConnectivityHandler.isConnected(world, pos, pos.relative(direction)));
                return BlockMovementChecks.CheckResult.PASS;
            }))
            .item(ItemSiloItem::new)
            .build()
            .register();

    public static final BlockEntry<FluidVesselBlock> FLUID_VESSEL = REGISTRATE.block("fluid_vessel", FluidVesselBlock::regular)
            .initialProperties(SharedProperties::copperMetal)
            .properties(p -> p.noOcclusion().isRedstoneConductor((p1, p2, p3) -> true))
            .transform(FeatureToggle.register(FeatureCategory.LOGISTICS))
            .onRegister(b -> BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
                if (state.getBlock() instanceof FluidVesselBlock)
                    return BlockMovementChecks.CheckResult.of(ConnectivityHandler.isConnected(world, pos, pos.relative(direction)));
                return BlockMovementChecks.CheckResult.PASS;
            }))
            .transform(displaySource(() -> CCDisplaySources.BOILER_STATUS))
            .transform(mountedFluidStorage(() -> CCMountedStorageTypes.FLUID_VESSEL))
            .onRegister(b -> MovementBehaviour.REGISTRY.register(b, new FluidTankMovementBehavior()))
            .item(FluidVesselItem::new)
            .build()
            .register();

    public static final BlockEntry<FluidVesselBlock> CREATIVE_FLUID_VESSEL =
            REGISTRATE.block("creative_fluid_vessel", FluidVesselBlock::creative)
                    .initialProperties(SharedProperties::copperMetal)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.COLOR_PURPLE))
                    .transform(FeatureToggle.registerDependent(FLUID_VESSEL))
                    .item(FluidVesselItem::new)
                    .properties(p -> p.rarity(Rarity.EPIC))
                    .build()
                    .register();

    public static final BlockEntry<InventoryAccessPortBlock> INVENTORY_ACCESS_PORT =
            REGISTRATE.block("inventory_access_port", InventoryAccessPortBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion())
                    .transform(FeatureToggle.register(FeatureCategory.LOGISTICS))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<InventoryBridgeBlock> INVENTORY_BRIDGE =
            REGISTRATE.block("inventory_bridge", InventoryBridgeBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion())
                    .transform(FeatureToggle.register(FeatureCategory.LOGISTICS))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<BrassChuteBlock> BRASS_CHUTE = REGISTRATE.block("brass_chute", BrassChuteBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .noOcclusion()
                    .isSuffocating((state, level, pos) -> false))
            .transform(FeatureToggle.register(FeatureCategory.LOGISTICS))
            .item(ChuteItem::new)
            .build()
            .register();

    public static final BlockEntry<DashboardBlock> DASHBOARD =
            REGISTRATE.block("dashboard", DashboardBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.mapColor(MapColor.PODZOL))
                    .transform(FeatureToggle.register(FeatureCategory.KINETIC))
                    .transform(displayTarget(() -> CCDisplayTargets.DASHBOARD))
                    .item()
                    .build()
                    .register();

    public static void register() {
        Mods.SIMULATED.executeIfInstalled(() -> SimCompatRegistry::register);
    }
}
