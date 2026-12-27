package com.hlysine.create_connected.registries;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.datagen.recipes.FeatureEnabledCondition;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class CCCraftingConditions {

    public static void register() {
        CreateConnected.getRegistrate().simple("feature_enabled", NeoForgeRegistries.Keys.CONDITION_CODECS, () -> FeatureEnabledCondition.CODEC);
    }
}
