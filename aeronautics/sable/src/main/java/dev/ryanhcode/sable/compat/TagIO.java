package dev.ryanhcode.sable.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import dev.ryanhcode.sable.util.SableDistUtil;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Bridges code that reads and writes compound tags with the game's value inputs and outputs
 */
public final class TagIO {
    private static final MapCodec<CompoundTag> CODEC = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

    /**
     * Writes all keys of the tag
     */
    public static void write(final ValueOutput output, final CompoundTag tag) {
        output.store(CODEC, tag);
    }

    /**
     * @return everything the input contains
     */
    public static CompoundTag read(final ValueInput input) {
        return input.read(CODEC).orElseGet(CompoundTag::new);
    }

    /**
     * @return the registries of the level, or of the running server or the level of the client when there is no level yet
     */
    public static HolderLookup.Provider registries(@Nullable final Level level) {
        if (level != null) {
            return level.registryAccess();
        }

        final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null ? server.registryAccess() : SableDistUtil.getClientLevel().registryAccess();
    }

    public static Tag writeBlockPos(final BlockPos pos) {
        return BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).getOrThrow();
    }

    public static Optional<BlockPos> readBlockPos(final CompoundTag tag, final String key) {
        return tag.read(key, BlockPos.CODEC);
    }

    /**
     * Works for empty stacks too
     */
    public static Tag writeItem(final HolderLookup.Provider registries, final ItemStack stack) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    /**
     * @return the stack, empty if it can't be read
     */
    public static ItemStack readItem(final HolderLookup.Provider registries, final Tag tag) {
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY);
    }

    public static CompoundTag collect(final HolderLookup.Provider registries, final Consumer<ValueOutput> writer) {
        final TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        writer.accept(output);
        return output.buildResult();
    }

    public static ValueInput input(final HolderLookup.Provider registries, final CompoundTag tag) {
        return TagValueInput.create(ProblemReporter.DISCARDING, registries, tag);
    }
}
