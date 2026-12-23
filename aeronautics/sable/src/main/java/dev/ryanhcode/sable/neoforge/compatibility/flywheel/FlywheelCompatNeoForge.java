package dev.ryanhcode.sable.neoforge.compatibility.flywheel;

import dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Objects;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

public class FlywheelCompatNeoForge {

    private static final Long2ObjectMap<SubLevelFlwRenderState> RENDER_POSES = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<>());

    public static void preVisualizationFrame(final Level level, final float partialTicks) {
        final ClientSubLevelContainer container = (ClientSubLevelContainer) SubLevelContainer.getContainer(level);

        if (container == null) {
            RENDER_POSES.clear();
            return;
        }

        final ObjectIterator<Long2ObjectMap.Entry<SubLevelFlwRenderState>> iter = RENDER_POSES.long2ObjectEntrySet().iterator();

        while (iter.hasNext()) {
            final Long2ObjectMap.Entry<SubLevelFlwRenderState> entry = iter.next();
            final long pos = entry.getLongKey();
            final SubLevelFlwRenderState poseEntry = entry.getValue();

            final int plotX = ChunkPos.getX(pos);
            final int plotZ = ChunkPos.getZ(pos);

            final SubLevel subLevel = container.getSubLevel(plotX, plotZ);

            if (subLevel == null || !Objects.equals(subLevel.getUniqueId(), poseEntry.subLevelID)) {
                iter.remove();
                continue;
            }

            // TODO: some other form of removal when we don't have any more flywheel contraption visuals to worry about?

            updateEntry((ClientSubLevel) subLevel, poseEntry, partialTicks);
        }
    }

    public static SubLevelFlwRenderState getInfo(final long plotCoord) {
        return RENDER_POSES.get(plotCoord);
    }

    /**
     * @return the pose of the sub-level the entity is in for this frame, or null outside of one
     */
    public static @Nullable Pose3dc getRenderPose(final Entity entity) {
        final SubLevelContainer container = SubLevelContainer.getContainer(entity.level());
        final ChunkPos chunkPos = entity.chunkPosition();

        if (container == null || !container.inBounds(chunkPos)) {
            return null;
        }

        final int plotX = (chunkPos.x() >> container.getLogPlotSize()) - container.getOrigin().x;
        final int plotZ = (chunkPos.z() >> container.getLogPlotSize()) - container.getOrigin().y;
        final SubLevelFlwRenderState state = getInfo(ChunkPos.pack(plotX, plotZ));
        return state != null ? state.renderPose : null;
    }

    private static void updateEntry(final ClientSubLevel clientSubLevel, final SubLevelFlwRenderState poseEntry, final float partialTicks) {
        poseEntry.subLevelID = clientSubLevel.getUniqueId();
        poseEntry.renderPose.set(clientSubLevel.renderPose(partialTicks));
    }

    public static void createRenderInfo(final Level level, final SubLevel subLevel) {
        final ClientSubLevelContainer container = (ClientSubLevelContainer) SubLevelContainer.getContainer(level);
        if (container == null) return;

        final ChunkPos plotPos = subLevel.getPlot().plotPos;
        final long plotCoord = ChunkPos.pack(plotPos.x() - container.getOrigin().x, plotPos.z() - container.getOrigin().y);

        RENDER_POSES.computeIfAbsent(plotCoord, x -> {
            final SubLevelFlwRenderState renderState = new SubLevelFlwRenderState();
            updateEntry((ClientSubLevel) subLevel, renderState, 1.0f);
            return renderState;
        });
    }

    public static class SubLevelFlwRenderState {
        public final Pose3d renderPose = new Pose3d();
        public UUID subLevelID;
    }
}
