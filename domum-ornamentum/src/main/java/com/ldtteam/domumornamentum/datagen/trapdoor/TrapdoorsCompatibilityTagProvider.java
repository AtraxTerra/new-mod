package com.ldtteam.domumornamentum.datagen.trapdoor;

import com.ldtteam.domumornamentum.block.ModBlocks;
import com.ldtteam.domumornamentum.datagen.global.BlockTagSection;
import com.ldtteam.domumornamentum.datagen.global.ModBlockTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import org.jetbrains.annotations.NotNull;

public class TrapdoorsCompatibilityTagProvider implements BlockTagSection
{

    @Override
    public void addTags(ModBlockTagsProvider host, HolderLookup.@NotNull Provider provider) {

        host.blockTag(BlockTags.TRAPDOORS)
          .add(
            ModBlocks.getInstance().getTrapdoor()
          );

        host.blockTag(BlockTags.WOODEN_TRAPDOORS)
          .add(
            ModBlocks.getInstance().getTrapdoor()
          );
    }

}
