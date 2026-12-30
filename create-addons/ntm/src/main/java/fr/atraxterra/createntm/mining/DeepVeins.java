package fr.atraxterra.createntm.mining;

import com.hbm.blockentity.BedrockOreBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.special.BedrockOreBaseItem;
import com.hbm.items.special.BedrockOreSet;
import com.hbm.world.NtmWorldgenFields;
import com.zurrtum.create.content.kinetics.drill.DrillBlock;
import fr.atraxterra.createntm.NtmConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * The veins NTM hides in the bedrock, under the drills of Create. NTM works them with its large mining drill, for ever: nothing
 * breaks the block, it only gives what it holds. A drill of Create does the same, at a pace of its own: the harder the vein (its
 * tier), the slower, and three times slower where NTM would ask for a drilling fluid, which a drill of Create has no tank for.
 *
 * <p>It works for a drill set in the ground, for one on a contraption, a train or a vehicle, which only has to stand there, and for
 * the borehead of Create: Offroad.
 */
public final class DeepVeins {
    /** How many drills side by side an item may go through to reach an inventory: a bank of five by five. */
    private static final int BANK = 25;

    private DeepVeins() {
    }

    public static boolean is(BlockState state) {
        return state.is(ModBlocks.ORE_BEDROCK.get());
    }

    /** The hardness of a vein for a drill of Create, where NTM says that nothing breaks it. */
    public static float hardness(BlockGetter level, BlockPos pos) {
        float base = (float) NtmConfig.get(NtmConfig.VEIN_HARDNESS);
        if (level.getBlockEntity(pos) instanceof BedrockOreBlockEntity vein) {
            return base * (1 + Math.max(1, vein.tier)) / 2 * (vein.acid == null ? 1 : 3);
        }
        return base;
    }

    /** What the vein gives once, as to the large mining drill with a plain bit. */
    public static ItemStack draw(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof BedrockOreBlockEntity vein) || vein.resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack product = vein.resource.copy();
        if (product.getItem() instanceof BedrockOreBaseItem) {
            BedrockOreBaseItem.setOreAmount(product, NtmWorldgenFields.get(level).bedrock(), BedrockOreSet.OF.get().apply(level), pos.getX(), pos.getZ(), 1);
        }
        return product;
    }

    /** The dust of a drawn vein: the block stays. */
    public static void burst(ServerLevel level, BlockPos pos) {
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(level.getBlockState(pos)));
    }

    /**
     * A drill in the ground, or on the blocks of a vehicle, has drawn from a vein. There is no hole for the item to fall into: it goes
     * to an inventory against the drill, or against a drill next to it, and waits there while it is full. Without any, it lies on the
     * vein.
     */
    public static void deliver(ServerLevel level, BlockPos drill, BlockPos vein) {
        ItemStack stack = draw(level, vein);
        burst(level, vein);
        if (stack.isEmpty()) {
            return;
        }
        boolean inventory = false;
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        seen.add(drill);
        next.add(drill);
        while (!next.isEmpty() && !stack.isEmpty()) {
            BlockPos at = next.poll();
            for (Direction side : Direction.values()) {
                BlockPos beside = at.relative(side);
                if (beside.equals(vein) || !level.isLoaded(beside)) {
                    continue;
                }
                if (level.getBlockState(beside).getBlock() instanceof DrillBlock) {
                    if (seen.size() < BANK && seen.add(beside)) {
                        next.add(beside);
                    }
                    continue;
                }
                ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, beside, side.getOpposite());
                if (handler == null) {
                    continue;
                }
                inventory = true;
                try (Transaction transaction = Transaction.openRoot()) {
                    int moved = ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), transaction);
                    transaction.commit();
                    stack = stack.copyWithCount(stack.getCount() - moved);
                }
                if (stack.isEmpty()) {
                    return;
                }
            }
        }
        if (!inventory) {
            drop(level, drill, vein, stack);
        }
    }

    /** Beside the drill if there is room, above the vein otherwise. A vehicle is far from its own blocks: always above the vein. */
    private static void drop(ServerLevel level, BlockPos drill, BlockPos vein, ItemStack stack) {
        Vec3 place = Vec3.atBottomCenterOf(vein.above()).add(0, 0.1, 0);
        if (drill.distManhattan(vein) <= 1) {
            for (Direction side : Direction.values()) {
                BlockPos beside = drill.relative(side);
                if (!beside.equals(vein) && level.getBlockState(beside).getCollisionShape(level, beside).isEmpty()) {
                    place = Vec3.atBottomCenterOf(beside).add(0, 0.1, 0);
                    break;
                }
            }
        }
        ItemEntity item = new ItemEntity(level, place.x, place.y, place.z, stack);
        item.setDefaultPickUpDelay();
        item.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(item);
    }
}
