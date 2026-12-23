package com.minecolonies.core.client;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.util.constant.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.minecolonies.api.util.constant.translation.DebugTranslationConstants.*;

/**
 * Tells about the current or closest colony on the debug screen.
 */
public class ColonyDebugEntry implements DebugScreenEntry
{
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "colony");

    @Override
    public void display(
        @NotNull final DebugScreenDisplayer displayer,
        @Nullable final Level serverOrClientLevel,
        @Nullable final LevelChunk clientChunk,
        @Nullable final LevelChunk serverChunk)
    {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null)
        {
            return;
        }

        final BlockPos pos = mc.player.blockPosition();
        IColony colony = IColonyManager.getInstance().getIColony(mc.level, pos);
        if (colony != null)
        {
            displayer.addLine(colony.getName() + " : " + Component.translatableEscape(DEBUG_BLOCKS_FROM_CENTER, (int) Math.sqrt(colony.getDistanceSquared(pos))).getString());
            return;
        }

        if (IColonyManager.getInstance().isFarEnoughFromColonies(mc.level, pos))
        {
            displayer.addLine(Component.translatableEscape(DEBUG_NO_CLOSE_COLONY).getString());
            return;
        }

        colony = IColonyManager.getInstance().getClosestIColony(mc.level, pos);
        if (colony != null)
        {
            displayer.addLine(Component.translatableEscape(DEBUG_NEXT_COLONY,
                (int) Math.sqrt(colony.getDistanceSquared(pos)),
                IColonyManager.getInstance().getMinimumDistanceBetweenTownHalls()).getString());
        }
    }
}
