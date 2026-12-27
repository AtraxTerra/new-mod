package dev.qwxon.tracks.content.blocks.sable_track;

import dev.qwxon.tracks.index.TracksItems;
import net.minecraft.world.item.ItemStack;

/**
 * What a track mount carries
 */
public enum SableTrackPart {
    NONE(SableTrackRole.MOUNT, 0.0, 0.0, 0.0, 0.0, 0, 1.0F),
    SMALL_SUSPENSION(SableTrackRole.SUSPENSION, 0.55, 0.6, 1.05, 1.0, 2, 0.75F),
    SUSPENSION(SableTrackRole.SUSPENSION, 0.75, 0.75, 1.35, 1.05, 3, 1.0F),
    LARGE_SUSPENSION(SableTrackRole.SUSPENSION, 0.95, 0.95, 1.65, 1.15, 4, 1.25F),
    SMALL_DRIVE(SableTrackRole.DRIVE, 0.6, 0.5, 1.5, 1.15, 2, 0.8F),
    DRIVE(SableTrackRole.DRIVE, 0.8, 0.55, 1.9, 1.25, 2, 1.0F),
    LARGE_DRIVE(SableTrackRole.DRIVE, 1.0, 0.7, 2.35, 1.35, 3, 1.25F);

    private final SableTrackRole role;
    private final double radius;
    private final double suspensionTravel;
    private final double driveMultiplier;
    private final double sideGripMultiplier;
    private final int contactSamples;
    private final float visualScale;

    SableTrackPart(final SableTrackRole role, final double radius, final double suspensionTravel, final double driveMultiplier, final double sideGripMultiplier, final int contactSamples, final float visualScale) {
        this.role = role;
        this.radius = radius;
        this.suspensionTravel = suspensionTravel;
        this.driveMultiplier = driveMultiplier;
        this.sideGripMultiplier = sideGripMultiplier;
        this.contactSamples = contactSamples;
        this.visualScale = visualScale;
    }

    public static SableTrackPart fromStack(final ItemStack stack) {
        if (stack.isEmpty()) {
            return NONE;
        } else if (TracksItems.SMALL_SUSPENSION_TRACK.isIn(stack)) {
            return SMALL_SUSPENSION;
        } else if (TracksItems.SUSPENSION_TRACK.isIn(stack)) {
            return SUSPENSION;
        } else if (TracksItems.LARGE_SUSPENSION_TRACK.isIn(stack)) {
            return LARGE_SUSPENSION;
        } else if (TracksItems.SMALL_TRACK_DRIVE_WHEEL.isIn(stack)) {
            return SMALL_DRIVE;
        } else if (TracksItems.TRACK_DRIVE_WHEEL.isIn(stack)) {
            return DRIVE;
        } else if (TracksItems.LARGE_TRACK_DRIVE_WHEEL.isIn(stack)) {
            return LARGE_DRIVE;
        }
        return NONE;
    }

    public SableTrackRole role() {
        return this.role;
    }

    public boolean appliesPhysics() {
        return this.role.appliesPhysics();
    }

    /** from the center of the wheel to the ground, track included */
    public double radius() {
        return this.radius;
    }

    public double suspensionTravel() {
        return this.suspensionTravel;
    }

    public double driveMultiplier() {
        return this.driveMultiplier;
    }

    public double sideGripMultiplier() {
        return this.sideGripMultiplier;
    }

    public int contactSamples() {
        return this.contactSamples;
    }

    /** the size of the model of the wheel */
    public float visualScale() {
        return this.visualScale;
    }
}
