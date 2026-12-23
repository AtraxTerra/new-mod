package dev.ryanhcode.offroad.client;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlock;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity;
import dev.ryanhcode.offroad.data.OffroadLang;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class SuspensionStrengthScrollBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {

    public SuspensionStrengthScrollBehaviour(final SmartBlockEntity be) {
        super(OffroadLang.translate("scroll_option.suspension_strength").component(), be, new ValueBox());
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        return new ValueSettingsBoard(this.label, WheelMountBlockEntity.MAX_SUSPENSION_STRENGTH, 20,
                ImmutableList.of(OffroadLang.translate("scroll_option.suspension_strength_label").component()),
                new ValueSettingsFormatter(settings -> Component.literal(String.valueOf(settings.value()))));
    }

    private static final class ValueBox extends ValueBoxTransform {

        private static float angle(final BlockState state) {
            return AngleHelper.horizontalAngle(state.getValue(WheelMountBlock.HORIZONTAL_FACING)) + 180;
        }

        @Override
        public void rotate(final BlockState state, final PoseStack ms) {
            TransformStack.of(ms)
                    .rotateYDegrees(angle(state))
                    .rotateXDegrees(90);
        }

        @Override
        public Vec3 getLocalOffset(final BlockState state) {
            return VecHelper.rotateCentered(VecHelper.voxelSpace(8, 15.5f, 11), angle(state), Direction.Axis.Y);
        }
    }
}
