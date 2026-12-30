package fr.atraxterra.createntm.diesel;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.FluidReserve;
import com.hbm.data.MachineData;
import com.hbm.inventory.fluid.NTMFluids;
import com.jesz.createdieselgenerators.api.PumpjackStrokeEvent;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/**
 * The deposits of NTM, and those of NTM Space, under a pumpjack of Diesel Generators: oil, natural gas, brine. It empties a bubble as the
 * pumpjack of NTM does, for the same yield from each block, but never outside its own chunk: that is also where it takes the oil of its
 * own mod. The oil of the bedrock, which NTM keeps for its fracking tower, never runs dry.
 */
final class Bubbles {
    /** How far a bubble is followed, up and down. */
    private static final int REACH = 64;

    private Bubbles() {
    }

    static void pump(PumpjackStrokeEvent event) {
        ServerLevel level = event.getLevel();
        BlockPos under = event.getDeposit();
        Block bottom = level.getBlockState(under).getBlock();
        if (!isBubble(bottom)) {
            return;
        }
        if (isEndless(bottom)) {
            FluidReserve reserve = FluidReserve.of(bottom);
            holds(event, reserve == null ? NTMFluids.OIL : reserve.primaryFluid());
            event.setPumped(event.getWanted(), Integer.MAX_VALUE);
            return;
        }
        LongArrayList full = fullBlocks(level, under);
        if (full.isEmpty()) {
            event.setPumped(0, 0);
            return;
        }
        RandomSource random = level.getRandom();
        BlockPos deposit = BlockPos.of(full.getLong(random.nextInt(full.size())));
        FluidReserve reserve = FluidReserve.of(level.getBlockState(deposit).getBlock());
        double each;
        if (reserve != null) {
            // the brine has no measure of its own: a block of it is worth a block of oil
            each = reserve.blockFluidAmount() > 0 ? reserve.blockFluidAmount() : 250;
            double suck = Math.max(1, MachineData.PUMPJACK_RESERVE_OIL_MULTIPLIER.get() * reserve.primaryAmount());
            holds(event, reserve.primaryFluid());
            reserve.drain(level, deposit, random, MachineData.PUMPJACK_RESERVE_DRAIN_MULTIPLIER.get() * event.getWanted() / suck);
        } else {
            double chance = MachineData.PUMPJACK_DRAIN_CHANCE.get();
            each = chance > 0 ? MachineData.PUMPJACK_OIL_PER_DEPOSIT.get() / chance : Integer.MAX_VALUE;
            if (random.nextDouble() < event.getWanted() / each) {
                level.setBlock(deposit, ModBlocks.ORE_OIL_EMPTY.get().defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        event.setPumped(event.getWanted(), (int) Math.min(Integer.MAX_VALUE - 1, full.size() * each));
    }

    /** The oil of NTM is the crude oil of Diesel Generators, which a pumpjack lifts by itself. */
    private static void holds(PumpjackStrokeEvent event, Fluid fluid) {
        event.setFluid(fluid == NTMFluids.OIL ? null : fluid);
    }

    /** The oil of the bedrock. */
    private static boolean isEndless(Block block) {
        FluidReserve reserve = FluidReserve.of(block);
        return block == ModBlocks.ORE_BEDROCK_OIL.get() || reserve != null && reserve.requiresFracking();
    }

    private static boolean isBubble(Block block) {
        return isEmpty(block) || block == ModBlocks.ORE_OIL.get() || block == ModBlocks.ORE_BEDROCK_OIL.get() || FluidReserve.of(block) != null;
    }

    private static boolean isEmpty(Block block) {
        return block == ModBlocks.ORE_OIL_EMPTY.get() || block instanceof FluidReserve.Drained;
    }

    /** The blocks which still hold something, in one piece with the one under the pipe. */
    private static LongArrayList fullBlocks(ServerLevel level, BlockPos from) {
        LongArrayList full = new LongArrayList();
        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayFIFOQueue next = new LongArrayFIFOQueue();
        next.enqueue(from.asLong());
        seen.add(from.asLong());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        while (!next.isEmpty()) {
            long at = next.dequeueLong();
            Block block = level.getBlockState(pos.set(at)).getBlock();
            if (!isBubble(block) || isEndless(block)) {
                continue;
            }
            if (!isEmpty(block)) {
                full.add(at);
            }
            for (Direction side : Direction.values()) {
                pos.set(at).move(side);
                if (pos.getX() >> 4 == from.getX() >> 4 && pos.getZ() >> 4 == from.getZ() >> 4 && Math.abs(pos.getY() - from.getY()) <= REACH
                    && seen.add(pos.asLong())) {
                    next.enqueue(pos.asLong());
                }
            }
        }
        return full;
    }
}
