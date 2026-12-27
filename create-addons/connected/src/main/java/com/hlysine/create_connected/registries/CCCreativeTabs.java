package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.config.FeatureToggle;
import com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlockEntity;
import com.hlysine.create_connected.registrate.ItemProviderEntry;
import com.hlysine.create_connected.registrate.RegistryEntry;
import com.zurrtum.create.AllCreativeModeTabs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.ArrayList;
import java.util.List;

public class CCCreativeTabs {

    public static final List<ItemProviderEntry<?, ?>> ITEMS = new ArrayList<>();

    static {
        ITEMS.addAll(List.of(
                CCBlocks.ENCASED_CHAIN_COGWHEEL,
                CCBlocks.CRANK_WHEEL,
                CCBlocks.LARGE_CRANK_WHEEL,
                CCBlocks.INVERTED_CLUTCH,
                CCBlocks.INVERTED_GEARSHIFT,
                CCBlocks.PARALLEL_GEARBOX,
                CCItems.VERTICAL_PARALLEL_GEARBOX,
                CCBlocks.SIX_WAY_GEARBOX,
                CCItems.VERTICAL_SIX_WAY_GEARBOX,
                CCBlocks.BRASS_GEARBOX,
                CCItems.VERTICAL_BRASS_GEARBOX,
                CCBlocks.CROSS_CONNECTOR,
                CCBlocks.SHEAR_PIN,
                CCBlocks.OVERSTRESS_CLUTCH,
                CCBlocks.CENTRIFUGAL_CLUTCH,
                CCBlocks.FREEWHEEL_CLUTCH,
                CCBlocks.BRAKE,
                CCBlocks.KINETIC_BRIDGE,
                CCBlocks.KINETIC_BATTERY,
                CCBlocks.ITEM_SILO,
                CCBlocks.FLUID_VESSEL,
                CCBlocks.CREATIVE_FLUID_VESSEL,
                CCBlocks.INVENTORY_ACCESS_PORT,
                CCBlocks.INVENTORY_BRIDGE,
                CCBlocks.BRASS_CHUTE,
                CCBlocks.DASHBOARD,
                CCBlocks.SEQUENCED_PULSE_GENERATOR,
                CCItems.LINKED_TRANSMITTER,
                CCItems.REDSTONE_LINK_WILDCARD,
                CCBlocks.EMPTY_FAN_CATALYST,
                CCBlocks.FAN_BLASTING_CATALYST,
                CCBlocks.FAN_SMOKING_CATALYST,
                CCBlocks.FAN_SPLASHING_CATALYST,
                CCBlocks.FAN_HAUNTING_CATALYST,
                CCItems.CONTROL_CHIP,
                CCItems.MUSIC_DISC_ELEVATOR,
                CCItems.MUSIC_DISC_INTERLUDE
        ));
    }

    public static final RegistryEntry<CreativeModeTab, CreativeModeTab> MAIN = CreateConnected.getRegistrate().simple("main", Registries.CREATIVE_MODE_TAB,
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.create_connected.main"))
                    .withTabsBefore(AllCreativeModeTabs.PALETTES_GROUP)
                    .icon(CCBlocks.BRASS_GEARBOX::asStack)
                    .displayItems(CCCreativeTabs::displayItems)
                    .build());

    public static void register() {
    }

    /**
     * Keeps the features which are turned off out of the search, whose content is the one of all tabs.
     */
    public static void hideItems(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(MAIN.getKey()) && !event.getTabKey().equals(CreativeModeTabs.SEARCH))
            return;
        for (ItemProviderEntry<?, ?> entry : ITEMS) {
            if (FeatureToggle.isEnabled(entry.getId()))
                continue;
            List<ItemStack> hidden = new ArrayList<>();
            event.getSearchEntries().stream().filter(entry::isIn).forEach(hidden::add);
            event.getParentEntries().stream().filter(entry::isIn).forEach(hidden::add);
            hidden.forEach(stack -> event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS));
        }
    }

    private static void displayItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        for (ItemProviderEntry<?, ?> item : ITEMS) {
            if (!FeatureToggle.isEnabled(item.getId()))
                continue;
            ItemStack stack = item.asStack();
            if (item == CCBlocks.KINETIC_BATTERY)
                stack.set(CCDataComponents.KINETIC_BATTERY_CHARGE, KineticBatteryBlockEntity.getMaxBatteryLevel());
            output.accept(stack);
        }
    }
}
