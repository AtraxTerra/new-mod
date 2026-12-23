package dev.simulated_team.simulated.content;

import com.zurrtum.create.AllItems;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Blocks whose item interaction runs even when the player is sneaking
 */
public class ItemUseOverrides {
    private static final Set<Block> OVERRIDES = new HashSet<>();

    public static void addBlock(final Block block) {
        OVERRIDES.add(block);
    }

    public static void onBlockActivated(final PlayerInteractEvent.RightClickBlock event) {
        if (event.getItemStack().is(AllItems.WRENCH)) {
            return;
        }

        final BlockState state = event.getLevel().getBlockState(event.getPos());
        if (event.getFace() == null || !OVERRIDES.contains(state.getBlock())) {
            return;
        }

        final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(event.getPos()), event.getFace(), event.getPos(), true);
        final InteractionResult result = state.useItemOn(event.getItemStack(), event.getLevel(), event.getEntity(), event.getHand(), hit);

        if (result.consumesAction()) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }
}
