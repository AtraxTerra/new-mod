package dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator;

import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerBrassDiodeScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.simulated_team.simulated.api.tooltip.GoggleInformation;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import dev.ryanhcode.sable.compat.TagIO;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.content.equipment.clipboard.ClipboardCloneable;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;


public class RedstoneAccumulatorBlockEntity extends SmartBlockEntity implements GoggleInformation, ClipboardCloneable {
    protected ServerScrollValueBehaviour inputDelay;
    protected int delayTicks;
    protected int outputSignal;
    protected LerpedFloat lerpedState;

    public RedstoneAccumulatorBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
        this.lerpedState = LerpedFloat.linear();
        this.delayTicks = 0;
        this.outputSignal = 0;
    }

    @Override
    public void initialize() {
        super.initialize();
        this.updateSignal();
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour<?>> behaviours) {
        this.inputDelay = new ServerBrassDiodeScrollValueBehaviour(this);
        this.inputDelay.between(2, 60 * 20 * 60);
        this.inputDelay.setValue(10);
        this.inputDelay.withCallback(this::inputDelayChanged);
        behaviours.add(this.inputDelay);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null) return;

        //check behind power and update block accordingly
        final Direction facing = this.getBlockState().getValue(RedstoneAccumulatorBlock.FACING);
        final boolean backSignal = this.getBlockState().getValue(RedstoneAccumulatorBlock.POWERED);
        final boolean sideSignal = this.getBlockState().getValue(RedstoneAccumulatorBlock.SIDE_POWERED);

        if(backSignal && sideSignal) return;
        if(!backSignal && !sideSignal) this.delayTicks = 0;

        int tempSignal = this.outputSignal;
        if (this.delayTicks == this.inputDelay.getValue()) {
            if (backSignal) {
                tempSignal++;
                this.delayTicks = 0;
            } else if (sideSignal) {
                tempSignal--;
                this.delayTicks = 0;
            }

            if (tempSignal != this.outputSignal) this.setOutputSignal(tempSignal);
        } else {
            this.delayTicks = Math.min(this.delayTicks + 1 , this.inputDelay.getValue());
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
            this.level.updateNeighborsAt(this.worldPosition.relative(facing), this.getBlockState().getBlock());
        }
        if(this.level.isClientSide()) this.lerpedState.tickChaser();
        this.lerpedState.chase(this.outputSignal, 0.4, LerpedFloat.Chaser.EXP);
    }

    @Override
    protected void read(final ValueInput view, final boolean clientPacket) {
        final CompoundTag tag = TagIO.read(view);
        this.outputSignal = tag.getIntOr("OutputSignal", 0);
        this.delayTicks = tag.getIntOr("DelayTicks", 0);
        this.lerpedState.chase(this.outputSignal, 0.4, LerpedFloat.Chaser.EXP);
        super.read(view, clientPacket);
    }

    @Override
    protected void write(final ValueOutput view, final boolean clientPacket) {
        final CompoundTag tag = new CompoundTag();
        tag.putInt("OutputSignal", this.outputSignal);
        tag.putInt("DelayTicks", this.delayTicks);
        super.write(view, clientPacket);
        TagIO.write(view, tag);
    }

    private void inputDelayChanged(final Integer integer) {
        this.sendData();
    }

    public void updateSignal() {
        this.sendData();
    }

    public void setOutputSignal(final int output){
        boolean update = output != this.outputSignal;
        this.outputSignal = Mth.clamp(output, 0, 15);
        if (update) {
            this.updateFacingBlock(this.getBlockState().getBlock(), this.level);
        }
    }

    private void updateFacingBlock(final Block block, final Level levelIn) {
        levelIn.updateNeighborsAt(this.worldPosition, block);
        levelIn.updateNeighborsAt(this.worldPosition.relative(this.getBlockState().getValue(RedstoneAccumulatorBlock.FACING).getOpposite()), block);
    }

    @Override
    public String getClipboardKey() {
        return "Block";
    }

    @Override
    public boolean readFromClipboard(final ValueInput view, final Player player, final Direction direction, final boolean simulate) {
        return this.readTagFromClipboard(view.lookup(), TagIO.read(view), player, direction, simulate);
    }

    private boolean readTagFromClipboard(final HolderLookup.Provider provider, final CompoundTag tag, final Player player, final Direction direction, final boolean simulate) {
        if (!tag.contains("Inverted")) {
            return false;
        } else if (simulate) {
            return true;
        } else {
            final BlockState blockState = this.getBlockState();
            if (blockState.getValue(RedstoneAccumulatorBlock.INVERTED) != tag.getBooleanOr("Inverted", false)) {
                this.level.setBlockAndUpdate(this.worldPosition, blockState.cycle(RedstoneAccumulatorBlock.INVERTED));
            }

            return true;
        }
    }

    @Override
    public boolean writeToClipboard(final ValueOutput view, final Direction direction) {
        final CompoundTag tag = new CompoundTag();

        if (!this.writeTagToClipboard(TagIO.registries(this.getLevel()), tag, direction)) {
            return false;
        }

        TagIO.write(view, tag);
        return true;
    }

    private boolean writeTagToClipboard(final HolderLookup.Provider provider, final CompoundTag tag, final Direction direction) {
        tag.putBoolean("Inverted", this.getBlockState().getOptionalValue(RedstoneAccumulatorBlock.INVERTED).orElse(false));
        return true;
    }
}
