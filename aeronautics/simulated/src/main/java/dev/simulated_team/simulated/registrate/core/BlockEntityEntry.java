package dev.simulated_team.simulated.registrate.core;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class BlockEntityEntry<T extends BlockEntity> extends RegistryEntry<BlockEntityType<?>, BlockEntityType<T>> {

    public BlockEntityEntry(final ResourceKey<BlockEntityType<?>> key) {
        super(key);
    }

    public T create(final BlockPos pos, final BlockState state) {
        return this.get().create(pos, state);
    }

    public boolean is(@Nullable final BlockEntity blockEntity) {
        return blockEntity != null && blockEntity.getType() == this.get();
    }

    public Optional<T> get(final BlockGetter level, final BlockPos pos) {
        return Optional.ofNullable(this.getNullable(level, pos));
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public T getNullable(final BlockGetter level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return this.is(blockEntity) ? (T) blockEntity : null;
    }
}
