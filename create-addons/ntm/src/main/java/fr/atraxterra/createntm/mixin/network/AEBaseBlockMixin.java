package fr.atraxterra.createntm.mixin.network;

import appeng.block.AEBaseBlock;
import fr.atraxterra.createntm.network.NetworkTurns;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** AE2 leaves this method to the game, which does nothing. Create, Sable and the structures of the game all ask it. */
@Mixin(AEBaseBlock.class)
public abstract class AEBaseBlockMixin extends Block {
    private AEBaseBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return NetworkTurns.rotate(super.rotate(state, rotation), rotation);
    }
}
