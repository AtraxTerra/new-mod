package dev.qwxon.tracks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import dev.qwxon.tracks.content.items.SuspensionKeyItem;
import dev.qwxon.tracks.mixin_interface.WheelMountOffsetAccess;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlock;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the suspension key move the wheels of Offroad and tune their suspension
 */
@Mixin(WheelMountBlockEntity.class)
public abstract class WheelMountOffsetMixin extends KineticBlockEntity implements WheelMountOffsetAccess {
    @Unique
    private static final double TRACKS_OFFSET_STEP = 0.125;

    @Shadow
    protected int clientSteeringSignalLeft;
    @Shadow
    protected int clientSteeringSignalRight;

    @Unique
    private double tracks$lateralOffset;
    @Unique
    private double tracks$lastLateralOffset;
    @Unique
    private double tracks$longitudinalOffset;
    @Unique
    private double tracks$lastLongitudinalOffset;
    @Unique
    private double tracks$heightOffset;
    @Unique
    private double tracks$lastHeightOffset;
    @Unique
    private double tracks$springMultiplier = 1.0;
    @Unique
    private double tracks$dampingMultiplier = 1.0;
    @Unique
    private double tracks$driveMultiplier = 1.0;
    @Unique
    private double tracks$gripMultiplier = 1.0;
    @Unique
    private boolean tracks$visualSuspensionHidden;

    public WheelMountOffsetMixin(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Shadow
    protected abstract double getLerpedYaw(double partialTick);

    @Unique
    private static double tracks$step(final double value, final int direction, final double min, final double max) {
        return Mth.clamp(Math.round(value / TRACKS_OFFSET_STEP + direction) * TRACKS_OFFSET_STEP, min, max);
    }

    @Unique
    private void tracks$changed() {
        this.setChanged();
        this.sendData();
    }

    @Override
    public double tracks$adjustLateralOffset(final int direction) {
        this.tracks$lateralOffset = tracks$step(this.tracks$lateralOffset, direction, -1.0, 1.5);
        this.tracks$changed();
        return this.tracks$lateralOffset;
    }

    @Override
    public double tracks$adjustLongitudinalOffset(final int direction) {
        this.tracks$longitudinalOffset = tracks$step(this.tracks$longitudinalOffset, direction, -1.0, 1.5);
        this.tracks$changed();
        return this.tracks$longitudinalOffset;
    }

    @Override
    public double tracks$adjustHeightOffset(final int direction) {
        this.tracks$heightOffset = tracks$step(this.tracks$heightOffset, direction, -0.75, 0.75);
        this.tracks$changed();
        return this.tracks$heightOffset;
    }

    @Override
    public double tracks$adjustTuning(final String key, final int direction) {
        final double step = key.equals("drive") ? 0.1 : 0.05;
        final double previous = switch (key) {
            case "spring" -> this.tracks$springMultiplier;
            case "damping" -> this.tracks$dampingMultiplier;
            case "drive" -> this.tracks$driveMultiplier;
            case "grip" -> this.tracks$gripMultiplier;
            default -> 1.0;
        };
        final double value = Mth.clamp(Math.round(previous / step + direction) * step, SuspensionKeyItem.MIN_TUNING, SuspensionKeyItem.MAX_TUNING);
        switch (key) {
            case "spring" -> this.tracks$springMultiplier = value;
            case "damping" -> this.tracks$dampingMultiplier = value;
            case "drive" -> this.tracks$driveMultiplier = value;
            case "grip" -> this.tracks$gripMultiplier = value;
            default -> {
                return previous;
            }
        }
        this.tracks$changed();
        return value;
    }

    @Override
    public void tracks$resetTuning() {
        this.tracks$springMultiplier = 1.0;
        this.tracks$dampingMultiplier = 1.0;
        this.tracks$driveMultiplier = 1.0;
        this.tracks$gripMultiplier = 1.0;
        this.tracks$lateralOffset = 0.0;
        this.tracks$longitudinalOffset = 0.0;
        this.tracks$heightOffset = 0.0;
        this.tracks$changed();
    }

    @Override
    public double tracks$getLerpedLateralOffset(final float partialTicks) {
        return Mth.lerp(partialTicks, this.tracks$lastLateralOffset, this.tracks$lateralOffset);
    }

    @Override
    public double tracks$getLerpedLongitudinalOffset(final float partialTicks) {
        return Mth.lerp(partialTicks, this.tracks$lastLongitudinalOffset, this.tracks$longitudinalOffset);
    }

    @Override
    public double tracks$getLerpedHeightOffset(final float partialTicks) {
        return Mth.lerp(partialTicks, this.tracks$lastHeightOffset, this.tracks$heightOffset);
    }

    @Override
    public double tracks$getLerpedYaw(final float partialTicks) {
        return this.getLerpedYaw(partialTicks);
    }

    @Override
    public boolean tracks$isVisualSuspensionHidden() {
        return this.tracks$visualSuspensionHidden;
    }

    @Override
    public void tracks$toggleVisualSuspensionHidden() {
        this.tracks$visualSuspensionHidden = !this.tracks$visualSuspensionHidden;
        this.tracks$changed();
    }

    @Override
    public int tracks$getClientSteeringSignalLeft() {
        return this.clientSteeringSignalLeft;
    }

    @Override
    public int tracks$getClientSteeringSignalRight() {
        return this.clientSteeringSignalRight;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tracks$tickOffset(final CallbackInfo ci) {
        this.tracks$lastLateralOffset = this.tracks$lateralOffset;
        this.tracks$lastLongitudinalOffset = this.tracks$longitudinalOffset;
        this.tracks$lastHeightOffset = this.tracks$heightOffset;
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void tracks$write(final ValueOutput view, final boolean clientPacket, final CallbackInfo ci) {
        view.putDouble("TracksLateralOffset", this.tracks$lateralOffset);
        view.putDouble("TracksLongitudinalOffset", this.tracks$longitudinalOffset);
        view.putDouble("TracksHeightOffset", this.tracks$heightOffset);
        view.putDouble("TracksWheelSpringMultiplier", this.tracks$springMultiplier);
        view.putDouble("TracksWheelDampingMultiplier", this.tracks$dampingMultiplier);
        view.putDouble("TracksWheelDriveMultiplier", this.tracks$driveMultiplier);
        view.putDouble("TracksWheelGripMultiplier", this.tracks$gripMultiplier);
        view.putBoolean("TracksVisualSuspensionHidden", this.tracks$visualSuspensionHidden);
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void tracks$read(final ValueInput view, final boolean clientPacket, final CallbackInfo ci) {
        this.tracks$lateralOffset = view.getDoubleOr("TracksLateralOffset", 0.0);
        this.tracks$longitudinalOffset = view.getDoubleOr("TracksLongitudinalOffset", 0.0);
        this.tracks$heightOffset = view.getDoubleOr("TracksHeightOffset", 0.0);
        this.tracks$springMultiplier = view.getDoubleOr("TracksWheelSpringMultiplier", 1.0);
        this.tracks$dampingMultiplier = view.getDoubleOr("TracksWheelDampingMultiplier", 1.0);
        this.tracks$driveMultiplier = view.getDoubleOr("TracksWheelDriveMultiplier", 1.0);
        this.tracks$gripMultiplier = view.getDoubleOr("TracksWheelGripMultiplier", 1.0);
        this.tracks$visualSuspensionHidden = view.getBooleanOr("TracksVisualSuspensionHidden", false);
        if (clientPacket) {
            this.invalidateRenderBoundingBox();
        }
    }

    @ModifyConstant(method = "sable$physicsTick", constant = @Constant(doubleValue = 40.0))
    private double tracks$tuneSpring(final double original) {
        return original * this.tracks$springMultiplier;
    }

    /** The vertical speed is only read to damp it */
    @ModifyExpressionValue(method = "sable$physicsTick", at = @At(value = "FIELD", target = "Lorg/joml/Vector3d;y:D", opcode = Opcodes.GETFIELD))
    private double tracks$tuneDamping(final double original) {
        return original * this.tracks$dampingMultiplier;
    }

    @ModifyConstant(method = "sable$physicsTick", constant = @Constant(doubleValue = 1.75))
    private double tracks$tuneDrive(final double original) {
        return original * this.tracks$driveMultiplier;
    }

    @ModifyConstant(method = "sable$physicsTick", constant = @Constant(doubleValue = -0.6))
    private double tracks$tuneGrip(final double original) {
        return original * this.tracks$gripMultiplier;
    }

    @ModifyExpressionValue(method = {"sable$physicsTick", "computeMaxExtensionToTerrain"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;atCenterOf(Lnet/minecraft/core/Vec3i;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 tracks$offsetWheelCenter(final Vec3 original) {
        final Direction facing = this.getBlockState().getValue(WheelMountBlock.HORIZONTAL_FACING);
        return original.add(Vec3.atLowerCornerOf(facing.getClockWise().getUnitVec3i()).scale(this.tracks$lateralOffset))
                .add(Vec3.atLowerCornerOf(facing.getUnitVec3i()).scale(this.tracks$longitudinalOffset))
                .add(0.0, this.tracks$heightOffset, 0.0);
    }

    @ModifyReturnValue(method = "createRenderBoundingBox", at = @At("RETURN"))
    private AABB tracks$inflateRenderBounds(final AABB original) {
        return original.inflate(Math.abs(this.tracks$lateralOffset) + Math.abs(this.tracks$longitudinalOffset));
    }
}
