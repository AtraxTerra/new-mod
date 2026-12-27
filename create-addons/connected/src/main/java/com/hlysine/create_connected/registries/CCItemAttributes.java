package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.attributefilter.ItemDamageAttribute;
import com.hlysine.create_connected.content.attributefilter.ItemIdAttribute;
import com.hlysine.create_connected.content.attributefilter.ItemStackCountAttribute;
import com.zurrtum.create.api.registry.CreateRegistryKeys;
import com.zurrtum.create.content.logistics.item.filter.attribute.ItemAttributeType;

public class CCItemAttributes {

    public static final ItemAttributeType MAX_DAMAGE = register("max_damage", new ItemDamageAttribute.Type());
    public static final ItemAttributeType ID_CONTAINS = register("id_contains", new ItemIdAttribute.Type());
    public static final ItemAttributeType STACK_SIZE = register("stack_size", new ItemStackCountAttribute.Type());

    private static ItemAttributeType register(String id, ItemAttributeType type) {
        CreateConnected.getRegistrate().simple(id, CreateRegistryKeys.ITEM_ATTRIBUTE_TYPE, () -> type);
        return type;
    }

    public static void register() {
    }
}
