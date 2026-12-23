package dev.ryanhcode.sable.neoforge.mixin.compatibility.faunaengine;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.block.BlockSubLevelAssemblyListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * The blocks of a roost know each other by position, and its creatures know the position of the block that leads it.
 */
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.roost.RoostBlock", remap = false)
public class RoostBlockMixin implements BlockSubLevelAssemblyListener {

    @Override
    public void afterMove(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos) {
    }

    @Override
    public void afterAllMoved(final ServerLevel originLevel, final ServerLevel resultingLevel, final BlockState newState, final BlockPos oldPos, final BlockPos newPos, final SubLevelAssemblyHelper.AssemblyTransform transform) {
        final CompoundTag own = sable$save(originLevel, oldPos);
        if (own == null) {
            return;
        }

        final BlockPos controller = own.getLong("Controller").map(BlockPos::of).orElse(oldPos);
        final CompoundTag roost = sable$save(originLevel, controller);
        if (roost == null) {
            return;
        }

        final List<BlockPos> moved = new ArrayList<>();
        final List<BlockPos> left = new ArrayList<>();
        for (final BlockPos block : sable$blocks(controller, roost)) {
            (resultingLevel.getBlockState(transform.apply(block)).is(newState.getBlock()) ? moved : left).add(block);
        }

        // The whole roost is handled once, with the first of its moved blocks
        if (moved.isEmpty() || !moved.getFirst().equals(oldPos)) {
            return;
        }

        if (left.isEmpty()) {
            sable$setBlocks(resultingLevel, moved, roost, transform::apply);
            return;
        }

        // Like when a roost is broken in two, the creatures stay with one part and the other only keeps its builder
        final CompoundTag empty = new CompoundTag();
        if (roost.contains("PlacedBy")) {
            empty.put("PlacedBy", roost.get("PlacedBy"));
        }
        sable$setBlocks(resultingLevel, moved, empty, transform::apply);
        sable$setBlocks(originLevel, left, roost, UnaryOperator.identity());
    }

    @Unique
    private static List<BlockPos> sable$blocks(final BlockPos controller, final CompoundTag roost) {
        final List<BlockPos> blocks = new ArrayList<>();
        blocks.add(controller);
        for (final Tag member : roost.getListOrEmpty("Members")) {
            member.asLong().map(BlockPos::of).ifPresent(blocks::add);
        }
        return blocks;
    }

    @Unique
    private static void sable$setBlocks(final ServerLevel level, final List<BlockPos> blocks, final CompoundTag roost, final UnaryOperator<BlockPos> transform) {
        final BlockPos controller = transform.apply(blocks.getFirst());
        final CompoundTag state = roost.copy();
        state.remove("Controller");

        final ListTag members = new ListTag();
        for (final BlockPos block : blocks.subList(1, blocks.size())) {
            final BlockPos member = transform.apply(block);
            members.add(LongTag.valueOf(member.asLong()));

            final CompoundTag memberState = new CompoundTag();
            memberState.putLong("Controller", controller.asLong());
            sable$load(level, member, memberState);
        }
        state.put("Members", members);

        if (state.contains("FootprintMin") && state.contains("FootprintMax")) {
            final BlockPos a = transform.apply(BlockPos.of(state.getLongOr("FootprintMin", 0L)));
            final BlockPos b = transform.apply(BlockPos.of(state.getLongOr("FootprintMax", 0L)));
            state.putLong("FootprintMin", BlockPos.min(a, b).asLong());
            state.putLong("FootprintMax", BlockPos.max(a, b).asLong());
        }
        sable$load(level, controller, state);

        for (final Tag occupant : state.getListOrEmpty("Occupants")) {
            occupant.asCompound().flatMap(tag -> tag.read("Id", UUIDUtil.CODEC)).ifPresent(id -> {
                if (level.getEntity(id) instanceof final FaunaBaseInvoker creature) {
                    creature.sable$setRoostPosition(controller);
                }
            });
        }
    }

    @Unique
    private static CompoundTag sable$save(final ServerLevel level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity == null ? null : blockEntity.saveWithoutMetadata(level.registryAccess());
    }

    @Unique
    private static void sable$load(final ServerLevel level, final BlockPos pos, final CompoundTag tag) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            blockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
            blockEntity.setChanged();
        }
    }
}
