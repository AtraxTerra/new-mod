// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.client;

import com.jesz.createdieselgenerators.CDGDataComponents;
import com.jesz.createdieselgenerators.CDGItems;
import com.zurrtum.create.AllSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.jesz.createdieselgenerators.client.render.AndesiteGirderWrenchPreview;
import com.jesz.createdieselgenerators.client.sound.CDGSounds;
import com.jesz.createdieselgenerators.content.track_layers_bag.TrackLayersBagPlacement;

public final class CDGClientEvents {
    private CDGClientEvents() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            if (Minecraft.getInstance().level != null) {
                AndesiteGirderWrenchPreview.tick();
                TrackLayersBagPlacement.clientTick();
                tickOilScanners(Minecraft.getInstance().player);
            }
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> CDGSounds.reset());
    }

    /** The ticking of a scanner at work: items are only ticked by the server now. */
    private static void tickOilScanners(LocalPlayer player) {
        if (player == null || Minecraft.getInstance().isPaused())
            return;
        for (ItemStack stack : player.getInventory())
            if (stack.is(CDGItems.OIL_SCANNER.get()) && stack.has(CDGDataComponents.OIL_SCANNER_PROGRESS) && stack.getOrDefault(CDGDataComponents.OIL_SCANNER_STATE, 1) == 0)
                player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), AllSoundEvents.SCROLL_VALUE.getMainEvent(), SoundSource.PLAYERS, 0.2f, 1, true);
    }
}
