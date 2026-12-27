package fr.atraxterra.copycats.entity;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import fr.atraxterra.copycats.block.Copycat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The materials of a copycat, one for each of its slots
 */
public interface CopycatMaterials {

    static BlockState none() {
        return AllBlocks.COPYCAT_BASE.defaultBlockState();
    }

    static boolean isNone(final BlockState material) {
        return material.is(AllBlocks.COPYCAT_BASE);
    }

    /**
     * @return whether these are the materials of such a block. They might not be right after it was replaced
     */
    boolean fits(Copycat copycat);

    /**
     * @return how many slots there are
     */
    int count();

    /**
     * @return the block a slot looks like, {@link #none} without material
     */
    BlockState material(int slot);

    /**
     * @return the item which was used for the material and is given back with it. Empty when another slot of the block holds it
     */
    ItemStack item(int slot);

    /**
     * @return whether the textures of the material connect to the ones around
     */
    boolean connects(int slot);

    void set(int slot, BlockState material, ItemStack item);

    void setConnects(int slot, boolean connects);

    default boolean hasMaterial(final int slot) {
        return !isNone(this.material(slot));
    }

    /**
     * @return the first material of a copycat, also of the ones of Create
     */
    static BlockState main(final BlockGetter level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof final CopycatBlockEntity copycat ? copycat.getMaterial() : Blocks.AIR.defaultBlockState();
    }
}
