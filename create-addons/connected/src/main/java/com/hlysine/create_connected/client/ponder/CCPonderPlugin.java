package com.hlysine.create_connected.client.ponder;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.registrate.ItemProviderEntry;
import com.hlysine.create_connected.registrate.RegistryEntry;
import com.hlysine.create_connected.registries.CCBlocks;
import com.hlysine.create_connected.registries.CCItems;
import com.zurrtum.create.Create;
import com.zurrtum.create.client.infrastructure.ponder.AllCreatePonderTags;
import com.zurrtum.create.client.infrastructure.ponder.scenes.ChuteScenes;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class CCPonderPlugin implements PonderPlugin {
    @Override
    public @NotNull String getModId() {
        return CreateConnected.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> scenes = helper.withKeyFunction(RegistryEntry::getId);

        scenes.forComponents(CCBlocks.ENCASED_CHAIN_COGWHEEL)
                .addStoryBoard("chain_cogwheel", ChainCogwheelScenes::chainCogwheelAsRelay, AllCreatePonderTags.KINETIC_RELAYS);
        scenes.forComponents(CCBlocks.CRANK_WHEEL, CCBlocks.LARGE_CRANK_WHEEL)
                .addStoryBoard("crank_wheel", CrankWheelScenes::crankWheel, AllCreatePonderTags.KINETIC_SOURCES);
        scenes.forComponents(CCBlocks.INVERTED_CLUTCH)
                .addStoryBoard("inverted_clutch", InvertedClutchScenes::invertedClutch, AllCreatePonderTags.KINETIC_RELAYS);
        scenes.forComponents(CCBlocks.INVERTED_GEARSHIFT)
                .addStoryBoard("inverted_gearshift", InvertedGearshiftScenes::invertedGearshift, AllCreatePonderTags.KINETIC_RELAYS);
        scenes.forComponents(CCBlocks.PARALLEL_GEARBOX, CCItems.VERTICAL_PARALLEL_GEARBOX)
                .addStoryBoard("parallel_gearbox", ParallelGearboxScenes::parallelGearbox, AllCreatePonderTags.KINETIC_RELAYS);
        scenes.forComponents(CCBlocks.SIX_WAY_GEARBOX, CCItems.VERTICAL_SIX_WAY_GEARBOX)
                .addStoryBoard("six_way_gearbox", SixWayGearboxScenes::sixWayGearbox, AllCreatePonderTags.KINETIC_RELAYS);
        scenes.forComponents(CCBlocks.KINETIC_BRIDGE)
                .addStoryBoard("kinetic_bridge", KineticBridgeScene::kineticBridge, AllCreatePonderTags.KINETIC_RELAYS);
        scenes.forComponents(CCBlocks.KINETIC_BATTERY, CCItems.CHARGED_KINETIC_BATTERY)
                .addStoryBoard("kinetic_battery", KineticBatteryScene::kineticBattery, AllCreatePonderTags.KINETIC_SOURCES, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard("kinetic_battery_chaining", KineticBatteryScene::kineticBatteryChaining, AllCreatePonderTags.KINETIC_SOURCES, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard("kinetic_battery_automation", KineticBatteryScene::kineticBatteryAutomation, AllCreatePonderTags.KINETIC_SOURCES, AllCreatePonderTags.KINETIC_APPLIANCES);
        scenes.forComponents(CCBlocks.SEQUENCED_PULSE_GENERATOR)
                .addStoryBoard("sequenced_pulse_generator", SequencedPulseGeneratorScenes::pulseGenerator, AllCreatePonderTags.REDSTONE);
        scenes.forComponents(CCItems.LINKED_TRANSMITTER)
                .addStoryBoard("linked_transmitter", LinkedTransmitterScenes::linkedTransmitter, AllCreatePonderTags.REDSTONE);
        scenes.forComponents(CCBlocks.INVENTORY_ACCESS_PORT)
                .addStoryBoard("inventory_access_port", InventoryAccessPortScenes::inventoryAccessPort, AllCreatePonderTags.LOGISTICS);
        scenes.forComponents(CCBlocks.INVENTORY_BRIDGE)
                .addStoryBoard("inventory_bridge", InventoryBridgeScenes::inventoryBridge, AllCreatePonderTags.LOGISTICS)
                .addStoryBoard("inventory_bridge_filter", InventoryBridgeScenes::filtering, AllCreatePonderTags.LOGISTICS);
        scenes.forComponents(CCBlocks.BRASS_CHUTE)
                .addStoryBoard(Identifier.fromNamespaceAndPath(Create.MOD_ID, "chute/downward"), ChuteScenes::downward, AllCreatePonderTags.LOGISTICS)
                .addStoryBoard(Identifier.fromNamespaceAndPath(Create.MOD_ID, "chute/upward"), ChuteScenes::upward);
        scenes.forComponents(CCBlocks.DASHBOARD)
                .addStoryBoard("dashboard", DashboardScenes::dashboard, AllCreatePonderTags.DISPLAY_TARGETS);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<Identifier> helper) {
        PonderTagRegistrationHelper<RegistryEntry<?, ?>> tags = helper.withKeyFunction(RegistryEntry::getId);

        tags.addToTag(AllCreatePonderTags.KINETIC_SOURCES)
                .add(CCBlocks.CRANK_WHEEL)
                .add(CCBlocks.KINETIC_BATTERY);
        tags.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
                .add(CCBlocks.KINETIC_BATTERY);
        tags.addToTag(AllCreatePonderTags.KINETIC_RELAYS)
                .add(CCBlocks.ENCASED_CHAIN_COGWHEEL)
                .add(CCBlocks.INVERTED_CLUTCH)
                .add(CCBlocks.INVERTED_GEARSHIFT)
                .add(CCBlocks.PARALLEL_GEARBOX)
                .add(CCBlocks.SIX_WAY_GEARBOX)
                .add(CCBlocks.KINETIC_BRIDGE);
        tags.addToTag(AllCreatePonderTags.REDSTONE)
                .add(CCBlocks.SEQUENCED_PULSE_GENERATOR)
                .add(CCItems.LINKED_TRANSMITTER);
        tags.addToTag(AllCreatePonderTags.LOGISTICS)
                .add(CCBlocks.INVENTORY_ACCESS_PORT)
                .add(CCBlocks.INVENTORY_BRIDGE);
        tags.addToTag(AllCreatePonderTags.DISPLAY_TARGETS)
                .add(CCBlocks.DASHBOARD);
    }
}
