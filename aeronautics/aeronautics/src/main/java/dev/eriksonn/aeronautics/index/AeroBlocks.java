package dev.eriksonn.aeronautics.index;

import dev.simulated_team.simulated.registrate.core.Registrate;
import java.util.function.UnaryOperator;
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.AllItems;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.content.decoration.encasing.EncasingRegistry;
import dev.simulated_team.simulated.registrate.core.DyedBlockList;
import com.zurrtum.create.client.foundation.block.connected.SimpleCTBehaviour;
import dev.simulated_team.simulated.registrate.core.SharedProperties;
import com.zurrtum.create.client.foundation.utility.DyeHelper;
import dev.simulated_team.simulated.registrate.core.BlockBuilder;
import dev.simulated_team.simulated.registrate.core.BlockEntry;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.config.server.AeroStress;
import dev.eriksonn.aeronautics.content.blocks.hot_air.envelope.EnvelopeBlock;
import dev.eriksonn.aeronautics.content.blocks.hot_air.envelope.EnvelopeEncasedShaftBlock;
import dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner.HotAirBurnerBlock;
import dev.eriksonn.aeronautics.content.blocks.hot_air.steam_vent.SteamVentBlock;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.gyroscopic_propeller_bearing.GyroscopicPropellerBearingBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.andesite.AndesitePropellerBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.smart_propeller.SmartPropellerBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.wooden.WoodenPropellerBlock;
import dev.eriksonn.aeronautics.content.components.Levitating;
import dev.eriksonn.aeronautics.data.AeroBlockStateGen;
import dev.ryanhcode.sable.index.SableTags;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.data.SimBlockStateGen;
import dev.simulated_team.simulated.index.SimItems;
import dev.simulated_team.simulated.index.SimTags;
import dev.simulated_team.simulated.index.sounds.SimLazySoundType;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.simulated_tab.CreativeTabItemTransforms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.Tags;


public class AeroBlocks {
    private static final SimulatedRegistrate REGISTRATE = Aeronautics.getRegistrate();

    private static Boolean neverSpawn(final BlockState state, final BlockGetter blockGetter, final BlockPos pos, final EntityType<?> entity) {
        return false;
    }

    public static final BlockEntry<EnvelopeBlock> WHITE_ENVELOPE_BLOCK = REGISTRATE
            .block("white_envelope", p -> new EnvelopeBlock(p, DyeColor.WHITE))
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p.isValidSpawn(AeroBlocks::neverSpawn))
            .properties(p -> p.sound(new SimLazySoundType(1.0f, 1.0f,
                    AeroSoundEvents.ENVELOPE_BREAK::event,
                    () -> SoundEvents.WOOL_STEP,
                    AeroSoundEvents.ENVELOPE_PLACE::event,
                    AeroSoundEvents.ENVELOPE_HIT::event,
                    () -> SoundEvents.WOOL_FALL)))
            .properties(p -> p.mapColor(DyeColor.WHITE))
            .transform(flammable(30, 60))
            .item()
            .build()
            .register();

    public static final DyedBlockList<EnvelopeBlock> DYED_ENVELOPE_BLOCKS = new DyedBlockList<>(color -> {
        String colorName = color.getSerializedName();
        if (color == DyeColor.WHITE) {
            return WHITE_ENVELOPE_BLOCK;
        } else {
            return REGISTRATE.block(colorName + "_envelope", p -> new EnvelopeBlock(p, color))
                    .initialProperties(SharedProperties::wooden)
                    .properties(p -> p.isValidSpawn(AeroBlocks::neverSpawn))
                    .properties(p -> p.sound(
                            new SimLazySoundType(1.0f, 1.0f,
                                    AeroSoundEvents.ENVELOPE_BREAK::event,
                                    () -> SoundEvents.WOOL_STEP,
                                    AeroSoundEvents.ENVELOPE_PLACE::event,
                                    AeroSoundEvents.ENVELOPE_HIT::event,
                                    () -> SoundEvents.WOOL_FALL)))
                    .properties(p -> p.mapColor(color))
                    .transform(CreativeTabItemTransforms.VisibilityType.SEARCH_ONLY.applyBlock())
                    .transform(flammable(30, 60))
                    .item()
                    .build()
                    .register();
        }
    });

    public static final DyedBlockList<EnvelopeEncasedShaftBlock> ENVELOPE_ENCASED_SHAFTS = new DyedBlockList<>(color -> {
        String colorName = color.getSerializedName();

        return REGISTRATE.block(colorName + "_envelope_encased_shaft", p -> EnvelopeEncasedShaftBlock.withCanvas(p, color))
                .initialProperties(SharedProperties::wooden)
                .properties(p -> p.sound(SoundType.SCAFFOLDING))
                .properties(BlockBehaviour.Properties::noOcclusion)
                .properties(p -> p.sound(
                        new SimLazySoundType(1.0f, 1.0f,
                                AeroSoundEvents.ENVELOPE_BREAK::event,
                                () -> SoundEvents.WOOL_STEP,
                                AeroSoundEvents.ENVELOPE_PLACE::event,
                                AeroSoundEvents.ENVELOPE_HIT::event,
                                () -> SoundEvents.WOOL_FALL)))
                .properties(p -> p.mapColor(color))
                .transform(b -> b.transform(EncasingRegistry.addVariantTo(AllBlocks.SHAFT)))
                .transform(EncasingRegistry.addVariantTo(AllBlocks.SHAFT))
                .transform(CreativeTabItemTransforms.VisibilityType.INVISIBLE.applyBlock())
                .item()
                .transform(b -> b.build())
                .register();
    });

    public static final BlockEntry<HotAirBurnerBlock> HOT_AIR_BURNER =
            REGISTRATE.block("adjustable_burner", HotAirBurnerBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .properties(p -> p.lightLevel(HotAirBurnerBlock::getLightPower))
                    .transform(Registrate.displaySource(AeroDisplaySources.GAS_DISPLAY))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<SteamVentBlock> STEAM_VENT =
            REGISTRATE.block("steam_vent", SteamVentBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.sound(SoundType.NETHERITE_BLOCK))
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .item()
                    .build()
                    .transform(Registrate.displaySource(AeroDisplaySources.GAS_DISPLAY))
                    .register();

    public static final BlockEntry<PropellerBearingBlock> PROPELLER_BEARING =
            REGISTRATE.block("propeller_bearing", PropellerBearingBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.sound(SoundType.COPPER))
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .transform(AeroStress.setImpact(2.0))
                    .item()
                    .build()
                    .register();
    public static final BlockEntry<GyroscopicPropellerBearingBlock> GYROSCOPIC_PROPELLER_BEARING =
            REGISTRATE.block("gyroscopic_propeller_bearing", GyroscopicPropellerBearingBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.sound(SoundType.COPPER))
                    .transform(AeroStress.setImpact(2.0))
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<SmartPropellerBlock> SMART_PROPELLER =
            REGISTRATE.block("smart_propeller", SmartPropellerBlock::new)
                    .initialProperties(SharedProperties::softMetal)
                    .transform(AeroStress.setImpact(4.0))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<AndesitePropellerBlock> ANDESITE_PROPELLER =
            REGISTRATE.block("andesite_propeller", AndesitePropellerBlock::new)
                    .initialProperties(SharedProperties::wooden)
                    .properties(p -> p.sound(SoundType.WOOD))
                    .transform(AeroStress.setImpact(4.0))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<WoodenPropellerBlock> WOODEN_PROPELLER =
            REGISTRATE.block("wooden_propeller", WoodenPropellerBlock::new)
                    .initialProperties(SharedProperties::wooden)
                    .properties(p -> p.sound(SoundType.WOOD))
                    .transform(AeroStress.setImpact(4.0))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<MountedPotatoCannonBlock> MOUNTED_POTATO_CANNON =
            REGISTRATE.block("mounted_potato_cannon", MountedPotatoCannonBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .transform(AeroStress.setImpact(2.0))
                    .item()
                    .build()
                    .register();

    public static final BlockEntry<Block> LEVITITE = REGISTRATE.block("levitite", Block::new)
            .properties(p -> p.lightLevel($ -> 10))
            .properties(BlockBehaviour.Properties::noLootTable)
            .properties(p -> p.strength(7, 20))
            .properties(p -> p.sound(new SimLazySoundType(1.0f, 1.0f,
                    AeroSoundEvents.LEVITITE_BREAK::event,
                    () -> SoundEvents.AMETHYST_BLOCK_STEP,
                    AeroSoundEvents.LEVITITE_PLACE::event,
                    () -> SoundEvents.AMETHYST_BLOCK_HIT,
                    () -> SoundEvents.AMETHYST_BLOCK_FALL)))
            .item(BlockItem::new)
            .properties(p -> p.component(AeroDataComponents.LEVITATING, Levitating.LEVITITE))
            .build()
            .register();


    public static final BlockEntry<Block> PEARLESCENT_LEVITITE =
            REGISTRATE.block("pearlescent_levitite", Block::new)
                    .properties(p -> p.lightLevel($ -> 10))
                    .properties(BlockBehaviour.Properties::noLootTable)
                    .properties(p -> p.strength(7, 20))
                    .properties(p -> p.sound(new SimLazySoundType(1.0f, 1.0f,
                            AeroSoundEvents.LEVITITE_BREAK::event,
                            () -> SoundEvents.AMETHYST_BLOCK_STEP,
                            AeroSoundEvents.LEVITITE_PLACE::event,
                            () -> SoundEvents.AMETHYST_BLOCK_HIT,
                            () -> SoundEvents.AMETHYST_BLOCK_FALL)))
                    .item(BlockItem::new)
                    .properties(p -> p.component(AeroDataComponents.LEVITATING, Levitating.PEARLESCENT_LEVITITE))
                    .build()
                    .register();

    private static <B extends Block, R> UnaryOperator<BlockBuilder<B, R>> flammable(final int encouragement, final int flamability) {
        return builder -> builder.onRegisterAfter(Registries.BLOCK, block -> ((FireBlock) Blocks.FIRE)
                .setFlammable(block, encouragement, flamability));
    }

    public static void init() {

    }

}
