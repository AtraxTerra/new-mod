package dev.simulated_team.simulated.content.blocks.gimbal_sensor;

import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.ryanhcode.sable.compat.TagIO;
import dev.simulated_team.simulated.api.SidedValueSettings;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

public class GimbalSensorScrollValueBehaviour extends ServerScrollValueBehaviour implements SidedValueSettings {
    protected Direction lastSide = Direction.NORTH;
    protected int primaryValue;
    protected int secondaryValue;

    public GimbalSensorScrollValueBehaviour(final GimbalSensorBlockEntity be) {
        super(be);
        this.primaryValue = 0;
        this.secondaryValue = 0;
    }

    @Override
    public void setSettingsSide(final Direction side) {
        this.lastSide = side;
    }

    public boolean isPrimaryAxis() {
        final Direction.Axis blockAxis = this.blockEntity.getBlockState().getValue(GimbalSensorBlock.HORIZONTAL_AXIS);
        return this.lastSide.getAxis().isHorizontal() && this.lastSide.getAxis() != blockAxis;
    }

    @Override
    public void setValueSettings(final Player player, final ValueSettings valueSetting, final boolean ctrlHeld) {
        final int value = Math.max(0, valueSetting.value());
        if (!valueSetting.equals(this.getValueSettings()))
            this.playFeedbackSound(this);
        this.setValue(valueSetting.row() == 0 ? -value : value);
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(this.getValue() < 0 ? 0 : 1, Math.abs(this.getValue()));
    }

    @Override
    public void write(final ValueOutput view, final boolean clientPacket) {
        final CompoundTag nbt = new CompoundTag();
        nbt.putInt("ScrollValue1", this.primaryValue);
        nbt.putInt("ScrollValue2", this.secondaryValue);
        super.write(view, clientPacket);
        TagIO.write(view, nbt);
    }

    @Override
    public void read(final ValueInput view, final boolean clientPacket) {
        final CompoundTag nbt = TagIO.read(view);
        this.primaryValue = nbt.getIntOr("ScrollValue1", 0);
        this.secondaryValue = nbt.getIntOr("ScrollValue2", 0);
        super.read(view, clientPacket);
    }

    @Override
    public boolean writeToClipboard(final ValueOutput view, Direction side) {
        final CompoundTag tag = new CompoundTag();

        if (!this.writeTagToClipboard(TagIO.registries(this.getLevel()), tag, side)) {
            return false;
        }

        TagIO.write(view, tag);
        return true;
    }

    private boolean writeTagToClipboard(final HolderLookup.Provider registries, final CompoundTag tag, Direction side) {
        if(!acceptsValueSettings())
            return false;
        tag.putInt("ScrollValue1", this.primaryValue);
        tag.putInt("ScrollValue2", this.secondaryValue);
        return true;
    }

    @Override
    public boolean readFromClipboard(final ValueInput view, Player player, Direction side, boolean simulate) {
        return this.readTagFromClipboard(view.lookup(), TagIO.read(view), player, side, simulate);
    }

    private boolean readTagFromClipboard(final HolderLookup.Provider registries, final CompoundTag tag, Player player, Direction side, boolean simulate) {
        if(!acceptsValueSettings()) return false;
        if(!tag.contains("ScrollValue1") || !tag.contains("ScrollValue2")) return true;
        if(simulate) return true;
        this.primaryValue = tag.getIntOr("ScrollValue1", 0);
        this.secondaryValue = tag.getIntOr("ScrollValue2", 0);
        blockEntity.setChanged();
        blockEntity.sendData();
        return true;
    }

    @Override
    public int getValue() {
        return this.isPrimaryAxis() ? this.primaryValue : this.secondaryValue;
    }

    @Override
    public void setValue(int value) {
        value = Mth.clamp(value, this.min, this.max);
        if (value == this.getValue())
            return;
        if (this.isPrimaryAxis())
            this.primaryValue = value;
        else
            this.secondaryValue = value;
        //callback.accept(value);
        this.blockEntity.setChanged();
        this.blockEntity.sendData();
    }
}
