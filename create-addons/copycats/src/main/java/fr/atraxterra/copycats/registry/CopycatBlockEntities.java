package fr.atraxterra.copycats.registry;

import com.zurrtum.create.content.decoration.copycat.CopycatBlockEntity;
import fr.atraxterra.copycats.Copycats;
import fr.atraxterra.copycats.block.Copycat;
import fr.atraxterra.copycats.entity.MultiCopycatBlockEntity;
import fr.atraxterra.copycats.entity.SingleCopycatBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;
import java.util.stream.Collectors;

public class CopycatBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Copycats.ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatBlockEntity>> COPYCAT = register("copycat", SingleCopycatBlockEntity::new, false);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatBlockEntity>> MULTISTATE_COPYCAT = register("multistate_copycat", MultiCopycatBlockEntity::new, true);

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<CopycatBlockEntity>> register(final String name, final BlockEntityType.BlockEntitySupplier<CopycatBlockEntity> factory, final boolean multi) {
        return TYPES.register(name, () -> new BlockEntityType<>(factory, blocks(multi)));
    }

    private static Set<Block> blocks(final boolean multi) {
        return CopycatBlocks.BLOCKS.getEntries().stream().map(DeferredHolder::get).filter(block -> block instanceof final Copycat copycat && copycat.isMulti() == multi).collect(Collectors.toUnmodifiableSet());
    }
}
