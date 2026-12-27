package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.content.inventoryaccessport.InventoryAccessPortBlockEntity;
import com.hlysine.create_connected.content.inventorybridge.InventoryBridgeBlockEntity;
import com.hlysine.create_connected.content.itemsilo.ItemSiloBlockEntity;
import com.zurrtum.create.api.packager.InventoryIdentifier;

/**
 * Tells stock networks which blocks give access to the same inventory.
 */
public class CCInventoryIdentifiers {
    public static void register() {
        InventoryIdentifier.REGISTRY.register(CCBlocks.INVENTORY_ACCESS_PORT.get(), (level, state, face) ->
                level.getBlockEntity(face.getPos()) instanceof InventoryAccessPortBlockEntity port ? port.getInventoryId() : null);
        InventoryIdentifier.REGISTRY.register(CCBlocks.INVENTORY_BRIDGE.get(), (level, state, face) ->
                level.getBlockEntity(face.getPos()) instanceof InventoryBridgeBlockEntity bridge ? bridge.getInventoryId() : null);
        InventoryIdentifier.REGISTRY.register(CCBlocks.ITEM_SILO.get(), (level, state, face) ->
                level.getBlockEntity(face.getPos()) instanceof ItemSiloBlockEntity silo ? silo.getInvId() : null);
    }
}
