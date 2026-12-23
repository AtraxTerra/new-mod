package dev.simulated_team.simulated.registrate.core;

import com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class BlockEntityBuilder<T extends BlockEntity, P> extends Builder<BlockEntityType<?>, BlockEntityType<T>, P, BlockEntityBuilder<T, P>> {

    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    /**
     * Stands for {@link BlockEntityRendererProvider}, which a dedicated server doesn't have: a lambda can't be linked
     * there when the client class is its type.
     */
    @FunctionalInterface
    public interface RendererFactory<T extends BlockEntity, S extends BlockEntityRenderState> {
        BlockEntityRenderer<T, S> create(BlockEntityRendererProvider.Context context);
    }

    private final BlockEntityFactory<T> factory;
    private final List<Supplier<? extends Block>> validBlocks = new ArrayList<>();
    /* only read on the client, the types can't be used before */
    @Nullable Supplier<?> renderer;
    @Nullable Supplier<?> visual;
    Predicate<? super T> renderNormally = blockEntity -> true;

    public BlockEntityBuilder(final Registrate owner, final P parent, final String name, final BlockEntityFactory<T> factory) {
        super(owner, parent, name, Registries.BLOCK_ENTITY_TYPE, BlockEntityEntry::new);
        this.factory = factory;
    }

    public BlockEntityBuilder<T, P> validBlock(final Supplier<? extends Block> block) {
        this.validBlocks.add(block);
        return this;
    }

    @SafeVarargs
    public final BlockEntityBuilder<T, P> validBlocks(final Supplier<? extends Block>... blocks) {
        this.validBlocks.addAll(List.of(blocks));
        return this;
    }

    public <S extends BlockEntityRenderState> BlockEntityBuilder<T, P> renderer(final Supplier<RendererFactory<? super T, S>> renderer) {
        this.renderer = renderer;
        return this;
    }

    /**
     * The vanilla renderer is skipped when there is a visual
     */
    public BlockEntityBuilder<T, P> visual(final Supplier<SimpleBlockEntityVisualizer.Factory<T>> visual) {
        return this.visual(visual, true);
    }

    public BlockEntityBuilder<T, P> visual(final Supplier<SimpleBlockEntityVisualizer.Factory<T>> visual, final boolean renderNormally) {
        return this.visual(visual, blockEntity -> renderNormally);
    }

    public BlockEntityBuilder<T, P> visual(final Supplier<SimpleBlockEntityVisualizer.Factory<T>> visual, final Predicate<T> renderNormally) {
        this.visual = visual;
        this.renderNormally = renderNormally;
        return this;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected BlockEntityType<T> create() {
        final Set<Block> blocks = this.validBlocks.stream().map(Supplier::get).collect(Collectors.toSet());
        return new BlockEntityType<>((pos, state) -> this.factory.create(this.getEntry(), pos, state), blocks);
    }

    @Override
    public BlockEntityEntry<T> register() {
        this.owner.blockEntities.add(this);
        return (BlockEntityEntry<T>) super.register();
    }
}
