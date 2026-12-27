package dev.qwxon.tracks.mixin_interface;

/**
 * What the suspension key can change on the wheel mounts of Offroad
 */
public interface WheelMountOffsetAccess {

    double tracks$adjustLateralOffset(int direction);

    double tracks$adjustLongitudinalOffset(int direction);

    double tracks$adjustHeightOffset(int direction);

    double tracks$adjustTuning(String key, int direction);

    void tracks$resetTuning();

    double tracks$getLerpedLateralOffset(float partialTicks);

    double tracks$getLerpedLongitudinalOffset(float partialTicks);

    double tracks$getLerpedHeightOffset(float partialTicks);

    double tracks$getLerpedYaw(float partialTicks);

    boolean tracks$isVisualSuspensionHidden();

    void tracks$toggleVisualSuspensionHidden();

    int tracks$getClientSteeringSignalLeft();

    int tracks$getClientSteeringSignalRight();
}
