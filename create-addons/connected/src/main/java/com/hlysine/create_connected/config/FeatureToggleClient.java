package com.hlysine.create_connected.config;

import com.hlysine.create_connected.compat.CreateConnectedJEI;
import com.hlysine.create_connected.compat.Mods;
import com.hlysine.create_connected.mixin.featuretoggle.CreativeModeTabsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Hides disabled features from the creative tabs and from JEI.
 */
final class FeatureToggleClient {

    private FeatureToggleClient() {
    }

    static void refreshItemVisibility() {
        Minecraft minecraft = Minecraft.getInstance();
        // configs are first loaded before the game exists, there is nothing to refresh then
        if (minecraft == null)
            return;
        // and later they are reloaded from the file watcher or the network threads
        minecraft.execute(() -> {
            CreativeModeTab.ItemDisplayParameters parameters = CreativeModeTabsAccessor.getCACHED_PARAMETERS();
            if (parameters != null)
                CreativeModeTabsAccessor.callBuildAllTabContents(parameters);
            Mods.JEI.executeIfInstalled(() -> CreateConnectedJEI::refreshItemList);
        });
    }
}
