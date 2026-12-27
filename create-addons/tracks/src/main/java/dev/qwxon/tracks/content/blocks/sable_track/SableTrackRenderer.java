package dev.qwxon.tracks.content.blocks.sable_track;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import dev.qwxon.tracks.client.TrackBelt;
import dev.qwxon.tracks.client.TrackPath;
import dev.qwxon.tracks.index.TracksPartialModels;
import dev.qwxon.tracks.index.TracksSpriteShifts;
import dev.ryanhcode.offroad.index.OffroadPartialModels;
import dev.simulated_team.simulated.client.render.KineticBlockEntityRenderer;
import dev.simulated_team.simulated.client.render.MultiBufferSource;
import dev.simulated_team.simulated.client.render.SimSheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Every mount draws its own wheel and the part of the belt around it. In the coordinates used here the mount looks to
 * -Z and the track goes along X.
 */
public class SableTrackRenderer extends KineticBlockEntityRenderer<SableTrackBlockEntity> {
    private static final float SMALL_BELT_WIDTH = 13.8F / 16.0F;
    private static final float BELT_WIDTH = 15.0F / 16.0F;

    public SableTrackRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final SableTrackBlockEntity be, final float partialTicks, final PoseStack ms, final MultiBufferSource buffer, final int light, final int overlay) {
        final BlockState state = be.getBlockState();
        final Direction facing = be.facing();
        final SableTrackPart part = be.effectivePart();
        final VertexConsumer vb = buffer.getBuffer(SimSheets.cutout());
        final boolean shaft = !state.getValue(SableTrackBlock.HIDDEN) && part.role() != SableTrackRole.SUSPENSION;
        if (shaft) {
            renderRotatingBuffer(be, CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, facing.getOpposite()), ms, vb, light);
        }

        // the wheel is one block in front, with its own light
        final int frontLight = be.getLevel() == null ? light : LightCoordsUtil.getLightCoords(be.getLevel(), be.getBlockPos().relative(facing));
        final double side = be.getLerpedLateralOffset(partialTicks);
        final double depth = be.getLerpedLongitudinalOffset(partialTicks);

        ms.pushPose();
        TransformStack.of(ms).center().rotateYDegrees(AngleHelper.horizontalAngle(facing.getOpposite())).uncenter();
        if (part.appliesPhysics()) {
            final List<Mounted> track = track(be, facing, partialTicks);
            final double travel = travel(track, facing, partialTicks);
            final double height = wheelHeight(be, part, partialTicks);
            if (part.role() == SableTrackRole.SUSPENSION && !be.isVisualSuspensionHidden()) {
                renderSuspension(state, ms, vb, frontLight, side, depth, height, part.visualScale());
            }

            ms.pushPose();
            ms.translate(0.5 + side, 0.5 + height, -0.5 - depth);
            ms.mulPose(Axis.ZP.rotation((float) (-travel / (part.radius() - TrackBelt.BAND) % (Math.PI * 2.0))));
            if (shaft) {
                // the other half of the shaft turns with the wheel
                for (final double z : new double[]{0.0, 0.5 + depth}) {
                    ms.pushPose();
                    ms.translate(-0.5, -0.5, z - 0.5);
                    CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.SOUTH).light(frontLight).renderInto(ms.last(), vb);
                    ms.popPose();
                }
            }
            ms.mulPose(Axis.YP.rotationDegrees(90.0F));
            ms.scale(part.visualScale(), part.visualScale(), part.visualScale());
            CachedBuffers.partial(part.role() == SableTrackRole.DRIVE ? TracksPartialModels.COGS : TracksPartialModels.WHEELS, state)
                    .light(frontLight)
                    .translate(-0.5F, -0.5F, -0.5F)
                    .renderInto(ms.last(), vb);
            ms.popPose();

            ms.pushPose();
            ms.translate(0.5, 0.5, -0.5 - depth);
            renderBelt(be, part, track, travel, ms, vb, frontLight);
            ms.popPose();
        } else if (!be.isVisualSuspensionHidden()) {
            renderSuspension(state, ms, vb, frontLight, side, depth, -0.5, 1.0F);
        }
        ms.popPose();
    }

    // ---- the track ----

    /**
     * @param resting the wheel when nothing pushes it up
     */
    private record Mounted(SableTrackBlockEntity mount, SableTrackPart part, TrackPath.Wheel wheel, TrackPath.Wheel resting) {
    }

    /**
     * @return the wheels in a row with this one, from the left to the right
     */
    private static List<Mounted> track(final SableTrackBlockEntity be, final Direction facing, final float partialTicks) {
        final List<Mounted> track = new ArrayList<>();
        final Direction along = facing.getClockWise();
        track.add(mounted(be, 0, partialTicks));
        for (final Direction direction : new Direction[]{along, along.getOpposite()}) {
            for (int step = 1; step <= SableTrackBlockEntity.SCAN_RANGE; step++) {
                final SableTrackBlockEntity mount = be.trackAt(direction, step, facing);
                if (mount == null || !mount.effectivePart().appliesPhysics()) {
                    break;
                }
                track.add(mounted(mount, direction == along ? step : -step, partialTicks));
            }
        }
        track.sort(Comparator.comparingDouble(mounted -> mounted.wheel().x()));
        return track;
    }

    private static Mounted mounted(final SableTrackBlockEntity mount, final int step, final float partialTicks) {
        final SableTrackPart part = mount.effectivePart();
        final boolean suspension = part.role() == SableTrackRole.SUSPENSION;
        final double x = step + mount.getLerpedLateralOffset(partialTicks);
        final double y = wheelHeight(mount, part, partialTicks);
        final double radius = part.radius() - TrackBelt.BAND;
        final double push = suspension ? mount.getLerpedExtension(partialTicks) - part.suspensionTravel() : 0.0;
        return new Mounted(mount, part, new TrackPath.Wheel(x, y, radius, suspension), new TrackPath.Wheel(x, y + push, radius, suspension));
    }

    private static double wheelHeight(final SableTrackBlockEntity mount, final SableTrackPart part, final float partialTicks) {
        final double height = mount.getLerpedHeightOffset(partialTicks);
        return part.role() == SableTrackRole.DRIVE ? 0.5 - part.radius() + height : height - 0.5 - mount.getLerpedExtension(partialTicks);
    }

    /**
     * The whole track follows one wheel, a suspension wheel if there is one: they know when they are off the ground.
     *
     * @return how far the track went to the right, in blocks
     */
    private static double travel(final List<Mounted> track, final Direction facing, final float partialTicks) {
        final Mounted leader = track.stream().filter(m -> m.part().role() == SableTrackRole.SUSPENSION).findFirst().orElse(track.getFirst());
        final double distance = leader.mount().getLerpedDistance(partialTicks);
        return facing == Direction.WEST || facing == Direction.SOUTH ? -distance : distance;
    }

    /**
     * Draws the parts of the belt that are closer to this wheel than to its neighbors
     */
    private static void renderBelt(final SableTrackBlockEntity be, final SableTrackPart part, final List<Mounted> track, final double travel, final PoseStack ms, final VertexConsumer vb, final int light) {
        int own = 0;
        while (track.get(own).mount() != be) {
            own++;
        }
        final double x = track.get(own).wheel().x();
        final double left = own == 0 ? Double.NEGATIVE_INFINITY : (track.get(own - 1).wheel().x() + x) / 2.0;
        final double right = own == track.size() - 1 ? Double.POSITIVE_INFINITY : (x + track.get(own + 1).wheel().x()) / 2.0;

        // the texture goes a whole number of times around the track, and the number doesn't change with the ground
        final TrackPath path = new TrackPath(track.stream().map(Mounted::wheel).toList());
        final double turns = Math.max(1.0, Math.round(new TrackPath(track.stream().map(Mounted::resting).toList()).length()));
        final double stretch = turns / path.length();

        final boolean small = part == SableTrackPart.SMALL_SUSPENSION || part == SableTrackPart.SMALL_DRIVE;
        final TrackBelt belt = new TrackBelt(ms.last(), vb, TracksSpriteShifts.belt(be.getBeltColor()).getTarget(), light, small ? SMALL_BELT_WIDTH : BELT_WIDTH);
        path.forEachPart((from, to, start, end) -> {
            final double middle = (from.x() + to.x()) / 2.0;
            if (middle >= left && middle < right) {
                belt.draw(from, to, start * stretch + travel, (end - start) * stretch);
            }
        });
    }

    // ---- the suspension ----

    /**
     * The arm and the spring of the wheel mounts of Offroad, down to the wheel
     */
    private static void renderSuspension(final BlockState state, final PoseStack ms, final VertexConsumer vb, final int light, final double side, final double depth, final double height, final float width) {
        final double armLength = 12.0 / 16.0;
        final double armHeight = height + 6.0 / 16.0;
        final double armAngle = Math.atan2(armHeight, armLength);
        final double springLength = 3.0 / 16.0;
        final double springHeight = height - 5.0 / 16.0;
        final double springAngle = Math.atan2(springHeight, springLength);
        final float springSpan = (float) Math.hypot(springHeight, springLength) - 4.0F / 16.0F;

        ms.pushPose();
        ms.translate(0.5 + side, 0.0, -depth);
        ms.scale(width, 1.0F, 1.0F);
        ms.translate(-0.5, 0.0, 0.0);

        ms.pushPose();
        ms.translate(0.5, 2.0 / 16.0, 0.5);
        ms.mulPose(Axis.XP.rotation((float) armAngle));
        ms.translate(-0.5, -0.5, -0.5);
        CachedBuffers.partial(OffroadPartialModels.TELE_OUTER, state).light(light).renderInto(ms.last(), vb);
        ms.translate(0.0, 0.0, 1.0 - Math.hypot(armHeight, armLength));
        CachedBuffers.partial(OffroadPartialModels.TELE_INNER, state).light(light).renderInto(ms.last(), vb);
        ms.popPose();

        ms.pushPose();
        ms.translate(0.0, height, 4.0 / 16.0);
        CachedBuffers.partial(OffroadPartialModels.TELE_MOUNT, state).light(light).renderInto(ms.last(), vb);
        ms.popPose();

        ms.pushPose();
        ms.translate(0.5, 15.0 / 16.0, 1.0 / 16.0);
        ms.mulPose(Axis.XP.rotation((float) (springAngle + Math.PI / 2.0)));
        ms.translate(-0.5, -15.0 / 16.0, -1.0 / 16.0);
        CachedBuffers.partial(OffroadPartialModels.SPRING_UPPER, state).light(light).renderInto(ms.last(), vb);
        CachedBuffers.partial(OffroadPartialModels.SPRING_MIDDLE, state).light(light)
                .translate(0.0F, 13.0F / 16.0F, 0.0F)
                .scale(1.0F, springSpan / (14.0F / 16.0F), 1.0F)
                .translateBack(0.0F, 13.0F / 16.0F, 0.0F)
                .renderInto(ms.last(), vb);
        CachedBuffers.partial(OffroadPartialModels.SPRING_LOWER, state).light(light)
                .translate(0.0F, 14.0F / 16.0F - springSpan, 0.0F)
                .renderInto(ms.last(), vb);
        ms.popPose();

        ms.popPose();
    }

    @Override
    public int getViewDistance() {
        return 512;
    }
}
