package com.jesz.createdieselgenerators.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.Event;
import org.jspecify.annotations.Nullable;

/**
 * A pumpjack goes down once, and its pipe stands on a block of the tag {@code createdieselgenerators:oil_deposit}. The oil comes
 * from the chunk, unless a listener says that it comes from this block, with {@link #setPumped}: a deposit of another mod. Posted
 * on {@link net.neoforged.neoforge.common.NeoForge#EVENT_BUS}, on the server.
 */
public class PumpjackStrokeEvent extends Event {
    private final ServerLevel level;
    private final BlockPos hole;
    private final BlockPos deposit;
    private final int wanted;
    private int pumped = -1;
    private int left;
    private @Nullable Fluid fluid;

    public PumpjackStrokeEvent(ServerLevel level, BlockPos hole, BlockPos deposit, int wanted) {
        this.level = level;
        this.hole = hole;
        this.deposit = deposit;
        this.wanted = wanted;
    }

    public ServerLevel getLevel() {
        return level;
    }

    /** The block of the pumpjack which holds the oil. */
    public BlockPos getHole() {
        return hole;
    }

    /** The block under the pipe. */
    public BlockPos getDeposit() {
        return deposit;
    }

    public BlockState getDepositState() {
        return level.getBlockState(deposit);
    }

    /** What this stroke can lift, in mB: no more than the room left in the hole. */
    public int getWanted() {
        return wanted;
    }

    /**
     * The oil comes from the block, not from the chunk.
     *
     * @param pumped what the listener took out of its deposit, in mB. What is above {@link #getWanted()} is lost
     * @param left what the deposit still holds, in mB, for the goggles; {@link Integer#MAX_VALUE} if it never runs dry
     */
    public void setPumped(int pumped, int left) {
        this.pumped = Math.max(0, pumped);
        this.left = Math.max(0, left);
    }

    /** What the block holds, if it is not crude oil: natural gas, brine... The pumpjack holds one fluid at a time. */
    public void setFluid(@Nullable Fluid fluid) {
        this.fluid = fluid;
    }

    /** The fluid of the deposit; null for the crude oil of this mod. */
    public @Nullable Fluid getFluid() {
        return fluid;
    }

    public boolean isHandled() {
        return pumped >= 0;
    }

    public int getPumped() {
        return Math.max(0, pumped);
    }

    public int getLeft() {
        return left;
    }
}
