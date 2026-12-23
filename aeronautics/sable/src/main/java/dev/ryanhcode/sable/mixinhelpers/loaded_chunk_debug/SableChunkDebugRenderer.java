package dev.ryanhcode.sable.mixinhelpers.loaded_chunk_debug;

import dev.ryanhcode.sable.mixinterface.loaded_chunk_debug.DebugChunkProviderAttachments;
import dev.ryanhcode.sable.mixinterface.loaded_chunk_debug.DebugLevelChunkExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class SableChunkDebugRenderer {

    public static void emitGizmos(final double camY) {
        final long time = System.currentTimeMillis();
        final Minecraft minecraft = Minecraft.getInstance();
        final Entity entity = minecraft.getCameraEntity();
        final ClientLevel level = minecraft.level;

        if (entity == null || level == null) {
            return;
        }

        final int minBuildHeight = level.getMinY();
        final int maxBuildHeight = level.getMaxY() + 1;

        for (final LevelChunk chunk : ((DebugChunkProviderAttachments) level.getChunkSource()).sable$loadedChunks()) {
            final ChunkPos pos = chunk.getPos();
            final float age = Mth.clamp(time - ((DebugLevelChunkExtension) chunk).sable$getLastUpdate(), 0, 1000) / 1000.0F;
            final int color = ARGB.colorFromFloat(1.0F, 1.0F - age, age, 0.0F);
            final double offset = (1 - age) / 10.0;

            square(pos, minBuildHeight + (camY > minBuildHeight ? offset : -offset), color);
            square(pos, maxBuildHeight + (camY < maxBuildHeight ? -offset : offset), color);
        }

        final ChunkPos cameraChunk = entity.chunkPosition();

        for (int x = 0; x <= 16; x += 16) {
            for (int z = 0; z <= 16; z += 16) {
                final double lineX = cameraChunk.getMinBlockX() + x;
                final double lineZ = cameraChunk.getMinBlockZ() + z;
                Gizmos.line(new Vec3(lineX, minBuildHeight, lineZ), new Vec3(lineX, maxBuildHeight, lineZ), 0xFFFFFF00);
            }
        }

        for (int y = minBuildHeight; y <= maxBuildHeight; y += 16) {
            square(cameraChunk, y, 0xFF0000FF);
        }
    }

    private static void square(final ChunkPos pos, final double y, final int color) {
        final double x = pos.getMinBlockX();
        final double z = pos.getMinBlockZ();
        Gizmos.rect(new Vec3(x, y, z), new Vec3(x + 16, y, z), new Vec3(x + 16, y, z + 16), new Vec3(x, y, z + 16), GizmoStyle.stroke(color));
    }
}
