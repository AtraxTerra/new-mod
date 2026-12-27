package dev.qwxon.tracks.content.blocks.sable_track;

public enum SableTrackRole {
    /** a mount with nothing on it */
    MOUNT,
    SUSPENSION,
    DRIVE;

    public boolean appliesPhysics() {
        return this != MOUNT;
    }
}
