// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.events;

import com.jesz.createdieselgenerators.CDGFluids;
import com.jesz.createdieselgenerators.content.tools.FueledToolFluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
import com.jesz.createdieselgenerators.CDGBlockEntityTypes;
import com.jesz.createdieselgenerators.CDGBlocks;
import com.jesz.createdieselgenerators.CDGItems;
import com.jesz.createdieselgenerators.content.tools.FueledToolFluidInventory;
import com.zurrtum.create.AllFluidItemInventory;
import net.minecraft.world.item.Item;
import com.jesz.createdieselgenerators.content.bulk_fermenter.BulkFermenterUnpackingHandler;
import com.jesz.createdieselgenerators.content.canister.SpoutCanisterFilling;
import com.jesz.createdieselgenerators.content.molds.BasinSpoutCasting;
import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.api.behaviour.spouting.BlockSpoutingBehaviour;

public class ModEvents {
    public static void setup() {
        BlockSpoutingBehaviour.BY_BLOCK_ENTITY.register(CDGBlockEntityTypes.CANISTER.get(), new SpoutCanisterFilling());
        BlockSpoutingBehaviour.BY_BLOCK_ENTITY.register(AllBlockEntityTypes.BASIN, new BasinSpoutCasting());
        BulkFermenterUnpackingHandler.register();
        registerFueledToolInventories();
    }

    /** The items which hold a fluid, for the other mods. The plain buckets are known to NeoForge. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new FueledToolFluidHandler(access),
            CDGItems.LIGHTER.get(), CDGItems.CHEMICAL_SPRAYER.get(), CDGItems.CHEMICAL_SPRAYER_LIGHTER.get(), CDGBlocks.CANISTER.asItem());
        for (var cement : CDGFluids.CONCRETE)
            event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new BucketResourceHandler(access), cement.getBucket().get());
    }

    private static void registerFueledToolInventories() {
        for (Item item : new Item[]{CDGItems.LIGHTER.get(), CDGItems.CHEMICAL_SPRAYER.get(), CDGItems.CHEMICAL_SPRAYER_LIGHTER.get(), CDGBlocks.CANISTER.asItem()})
            AllFluidItemInventory.ALL.put(item, new AllFluidItemInventory.Entry(FueledToolFluidInventory::new));
    }
}
