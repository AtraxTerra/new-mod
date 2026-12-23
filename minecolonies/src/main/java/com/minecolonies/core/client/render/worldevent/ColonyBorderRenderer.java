package com.minecolonies.core.client.render.worldevent;

import net.minecraft.network.chat.TextColor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.ldtteam.structurize.items.ModItems;
import com.ldtteam.structurize.util.WorldRenderMacros;
import com.minecolonies.api.IMinecoloniesAPI;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.IColonyView;
import com.minecolonies.api.colony.claim.IChunkClaimData;
import com.minecolonies.core.MineColonies;
import com.minecolonies.core.util.MutableChunkPos;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.HashMap;
import java.util.Map;

public class ColonyBorderRenderer
{
    private static final int RENDER_DIST_THRESHOLD = 3;
    private static final int CHUNK_SIZE = 16;
    private static final int PLAYER_CHUNK_STEP = CHUNK_SIZE / 4;

    private static List<Vertex> colonies           = null;
    private static List<Vertex> chunktickets       = null;
    private static ChunkPos                     lastPlayerChunkPos = null;
    private static IColonyView lastColony = null;

    static void render(final WorldEventContext ctx)
    {
        if (ctx.mainHandItem.getItem() != ModItems.buildTool.get() || !ctx.hasNearestColony())
        {
            return;
        }

        final ChunkPos playerChunkPos = ChunkPos.containing(ctx.clientPlayer.blockPosition());

        if (lastColony != ctx.nearestColony || !lastPlayerChunkPos.equals(playerChunkPos))
        {
            lastColony = ctx.nearestColony;
            lastPlayerChunkPos = playerChunkPos;

            final Map<ChunkPos, Integer> coloniesMap = new HashMap<>();
            final Map<ChunkPos, Integer> chunkticketsMap = new HashMap<>();
            final int nearestColonyId = ctx.nearestColony.getID();
            final int playerRenderDist = Math.max(ctx.clientRenderDist - RENDER_DIST_THRESHOLD, 2);
            final int range = Math.max(ctx.clientRenderDist, MineColonies.getConfig().getServer().maxColonySize.get());

            for (int chunkX = -range; chunkX <= range; chunkX++)
            {
                for (int chunkZ = -range; chunkZ <= range; chunkZ++)
                {
                    final LevelChunk chunk = ctx.clientLevel.getChunk(playerChunkPos.x() + chunkX, playerChunkPos.z() + chunkZ);
                    if (chunk.isEmpty()) { continue; }
                    final ChunkPos chunkPos = chunk.getPos();

                    final IChunkClaimData cap = IColonyManager.getInstance().getClaimData(ctx.nearestColony.getDimension(), chunkPos);;
                    if (cap != null)
                    {
                        coloniesMap.put(chunkPos, cap.getOwningColony());
                    }

                    if (ctx.nearestColony.getTicketedChunks().contains(chunkPos.pack()))
                    {
                        chunkticketsMap.put(chunkPos, nearestColonyId);
                    }
                    else
                    {
                        chunkticketsMap.put(chunkPos, 0);
                    }
                }
            }

            colonies = draw(ctx, coloniesMap, nearestColonyId, playerChunkPos, playerRenderDist);
            chunktickets = draw(ctx, chunkticketsMap, nearestColonyId, playerChunkPos, playerRenderDist);
        }

        final List<Vertex> p = Minecraft.getInstance().hasControlDown() ? chunktickets : colonies;
        if (p == null || p.isEmpty())
        {
            return;
        }

        ctx.pushPoseCameraToPos(lastPlayerChunkPos.getWorldPosition());
        ctx.submit(WorldRenderMacros.LINES, (pose, buffer) -> p.forEach(v -> buffer.addVertex(pose, v.x, v.y, v.z).setColor(v.color)));
        ctx.popPose();
    }

    private static List<Vertex> draw(final WorldEventContext ctx,
        final Map<ChunkPos, Integer> mapToDraw,
        final int playerColonyId,
        final ChunkPos playerChunkPos,
        final int playerRenderDist)
    {
        final MutableChunkPos mutableChunkPos = new MutableChunkPos(0, 0);
        final Map<Integer, Integer> colonyColours = new HashMap<>();
        final boolean useColonyColour = IMinecoloniesAPI.getInstance().getConfig().getClient().colonyteamborders.get();

        final List<Vertex> vertices = new ArrayList<>();
        mapToDraw.forEach((chunkPos, colonyId) -> {
            if (colonyId == 0 || chunkPos.x() <= playerChunkPos.x() - playerRenderDist || chunkPos.x() >= playerChunkPos.x() + playerRenderDist
                || chunkPos.z() <= playerChunkPos.z() - playerRenderDist || chunkPos.z() >= playerChunkPos.z() + playerRenderDist)
            {
                return;
            }

            final boolean isPlayerChunkX = colonyId == playerColonyId && chunkPos.x() == playerChunkPos.x();
            final boolean isPlayerChunkZ = colonyId == playerColonyId && chunkPos.z() == playerChunkPos.z();
            final float minX = chunkPos.getMinBlockX() - playerChunkPos.getMinBlockX();
            final float maxX = chunkPos.getMaxBlockX() - playerChunkPos.getMinBlockX() + 1.0f;
            final float minZ = chunkPos.getMinBlockZ() - playerChunkPos.getMinBlockZ();
            final float maxZ = chunkPos.getMaxBlockZ() - playerChunkPos.getMinBlockZ() + 1.0f;
            final int minY = ctx.clientLevel.getMinY();
            final int maxY = ctx.clientLevel.getMaxY() + 1;
            final int testedColonyId = colonyId;

            final int color;
            if (useColonyColour)
            {
                color = colonyColours.computeIfAbsent(colonyId, id ->
                {
                    final IColonyView colony = IMinecoloniesAPI.getInstance().getColonyManager().getColonyView(id, ctx.clientLevel.dimension());
                    final ChatFormatting team = colony != null ? colony.getTeamColonyColor()
                            : id == playerColonyId ? ChatFormatting.WHITE : ChatFormatting.RED;
                    return TextColor.fromLegacyFormat(team).getValue() | 0xff000000;
                });
            }
            else if (colonyId == playerColonyId)
            {
                color = 0xffffffff;
            }
            else
            {
                color = 0xffff4646;
            }

            mutableChunkPos.setX(chunkPos.x());
            mutableChunkPos.setZ(chunkPos.z() - 1);
            final boolean north = mapToDraw.getOrDefault(mutableChunkPos, -1) != testedColonyId;

            mutableChunkPos.setZ(chunkPos.z() + 1);
            final boolean south = mapToDraw.getOrDefault(mutableChunkPos, -1) != testedColonyId;

            mutableChunkPos.setX(chunkPos.x() + 1);
            mutableChunkPos.setZ(chunkPos.z());
            final boolean east = mapToDraw.getOrDefault(mutableChunkPos, -1) != testedColonyId;

            mutableChunkPos.setX(chunkPos.x() - 1);
            final boolean west = mapToDraw.getOrDefault(mutableChunkPos, -1) != testedColonyId;

            // vert lines
            if (north || west)
            {
                vertices.add(new Vertex(minX, minY, minZ, color));
                vertices.add(new Vertex(minX, maxY, minZ, color));
            }
            if (north || east)
            {
                vertices.add(new Vertex(maxX, minY, minZ, color));
                vertices.add(new Vertex(maxX, maxY, minZ, color));
            }
            if (south || west)
            {
                vertices.add(new Vertex(minX, minY, maxZ, color));
                vertices.add(new Vertex(minX, maxY, maxZ, color));
            }
            if (south || east)
            {
                vertices.add(new Vertex(maxX, minY, maxZ, color));
                vertices.add(new Vertex(maxX, maxY, maxZ, color));
            }

            // horizontal lines
            if (north)
            {
                if (isPlayerChunkX)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(minX + shift, minY, minZ, color));
                        vertices.add(new Vertex(minX + shift, maxY, minZ, color));
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(minX, y, minZ, color));
                        vertices.add(new Vertex(maxX, y, minZ, color));
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        vertices.add(new Vertex(minX, y, minZ, color));
                        vertices.add(new Vertex(maxX, y, minZ, color));
                    }
                }
            }
            if (south)
            {
                if (isPlayerChunkX)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(minX + shift, minY, maxZ, color));
                        vertices.add(new Vertex(minX + shift, maxY, maxZ, color));
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(minX, y, maxZ, color));
                        vertices.add(new Vertex(maxX, y, maxZ, color));
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        vertices.add(new Vertex(minX, y, maxZ, color));
                        vertices.add(new Vertex(maxX, y, maxZ, color));
                    }
                }
            }
            if (west)
            {
                if (isPlayerChunkZ)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(minX, minY, minZ + shift, color));
                        vertices.add(new Vertex(minX, maxY, minZ + shift, color));
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(minX, y, minZ, color));
                        vertices.add(new Vertex(minX, y, maxZ, color));
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        vertices.add(new Vertex(minX, y, minZ, color));
                        vertices.add(new Vertex(minX, y, maxZ, color));
                    }
                }
            }
            if (east)
            {
                if (isPlayerChunkZ)
                {
                    for (int shift = PLAYER_CHUNK_STEP; shift < CHUNK_SIZE; shift += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(maxX, minY, minZ + shift, color));
                        vertices.add(new Vertex(maxX, maxY, minZ + shift, color));
                    }
                    for (int y = minY + PLAYER_CHUNK_STEP; y < maxY; y += PLAYER_CHUNK_STEP)
                    {
                        vertices.add(new Vertex(maxX, y, minZ, color));
                        vertices.add(new Vertex(maxX, y, maxZ, color));
                    }
                }
                else
                {
                    for (int y = minY + CHUNK_SIZE; y < maxY; y += CHUNK_SIZE)
                    {
                        vertices.add(new Vertex(maxX, y, minZ, color));
                        vertices.add(new Vertex(maxX, y, maxZ, color));
                    }
                }
            }
        });

        return vertices;
    }

    /**
     * Cleanup on logout.
     */
    public static void cleanup()
    {
        colonies = null;
        chunktickets = null;
        lastColony = null;
        lastPlayerChunkPos = null;
    }

    private record Vertex(float x, float y, float z, int color)
    {
    }
}
