package com.hlysine.create_connected;

import com.hlysine.create_connected.config.CCConfigs;
import com.hlysine.create_connected.datagen.advancements.CCAdvancements;
import com.hlysine.create_connected.datagen.advancements.CCTriggers;
import com.hlysine.create_connected.registrate.Registrate;
import com.hlysine.create_connected.registries.CCArmInteractionPointTypes;
import com.hlysine.create_connected.registries.CCBlockEntityTypes;
import com.hlysine.create_connected.registries.CCBlocks;
import com.hlysine.create_connected.registries.CCCraftingConditions;
import com.hlysine.create_connected.registries.CCCreativeTabs;
import com.hlysine.create_connected.registries.CCDataComponents;
import com.hlysine.create_connected.registries.CCDisplaySources;
import com.hlysine.create_connected.registries.CCDisplayTargets;
import com.hlysine.create_connected.registries.CCInteractionBehaviours;
import com.hlysine.create_connected.registries.CCInventoryIdentifiers;
import com.hlysine.create_connected.registries.CCItemAttributes;
import com.hlysine.create_connected.registries.CCItems;
import com.hlysine.create_connected.registries.CCMountedStorageTypes;
import com.hlysine.create_connected.registries.CCMovementBehaviours;
import com.hlysine.create_connected.registries.CCPackets;
import com.hlysine.create_connected.registries.CCSoundEvents;
import com.hlysine.create_connected.registries.CCUnpackingHandlers;
import com.mojang.logging.LogUtils;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(CreateConnected.MODID)
public class CreateConnected {
    public static final String MODID = "create_connected";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final Registrate REGISTRATE = new Registrate(MODID);

    public CreateConnected(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        modEventBus.addListener(CreateConnected::commonSetup);
        modEventBus.addListener(CCTriggers::register);
        modEventBus.addListener(CCPackets::register);
        modEventBus.addListener(CCCreativeTabs::hideItems);

        CCSoundEvents.register();
        CCDataComponents.register();
        CCBlocks.register();
        CCItems.register();
        CCBlockEntityTypes.register();
        CCCreativeTabs.register();
        CCCraftingConditions.register();
        CCArmInteractionPointTypes.register();
        CCItemAttributes.register();
        CCMountedStorageTypes.register();
        CCDisplaySources.register();
        CCDisplayTargets.register();
        CCAdvancements.register();

        CCConfigs.register(modContainer);

        LegacyData.register();
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Create sorted the known types before the ones of this mod were registered
            ArmInteractionPointType.register();
            CCInteractionBehaviours.register();
            CCMovementBehaviours.register();
            CCUnpackingHandlers.register();
            CCInventoryIdentifiers.register();
        });
    }

    public static Registrate getRegistrate() {
        return REGISTRATE;
    }

    public static Identifier asResource(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
