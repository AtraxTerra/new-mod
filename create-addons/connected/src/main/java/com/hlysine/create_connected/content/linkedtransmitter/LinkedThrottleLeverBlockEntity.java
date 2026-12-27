package com.hlysine.create_connected.content.linkedtransmitter;

import com.hlysine.create_connected.registries.CCItems;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.content.redstone.link.ServerLinkBehaviour;
import dev.simulated_team.simulated.content.blocks.throttle_lever.ThrottleLeverBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

public class LinkedThrottleLeverBlockEntity extends ThrottleLeverBlockEntity {
    /**
     * set to false if the module item is already returned to player via wrenching
     */
    public boolean containsBase = true;
    private ServerLinkBehaviour link;

    public LinkedThrottleLeverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        behaviours.add(link = ServerLinkBehaviour.transmitter(this, this::getState));
    }

    @Override
    public void initialize() {
        super.initialize();
        transmit();
    }

    public void transmit() {
        if (link != null)
            link.notifySignalChange();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
        super.preRemoveSideEffects(pos, oldState);
        if (containsBase)
            Block.popResource(level, pos, CCItems.LINKED_TRANSMITTER.asStack());
    }

    @Override
    public void setSignal(int signal) {
        super.setSignal(signal);
        transmit();
        level.setBlock(worldPosition, getBlockState().setValue(BlockStateProperties.POWERED, getState() > 0), Block.UPDATE_ALL);
    }
}
