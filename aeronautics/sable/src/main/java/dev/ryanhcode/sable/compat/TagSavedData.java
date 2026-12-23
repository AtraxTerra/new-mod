package dev.ryanhcode.sable.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Builds a {@link SavedDataType} for level-bound data that reads and writes itself as a compound tag.
 */
public final class TagSavedData {
    private TagSavedData() {
    }

    public static <T extends SavedData> SavedDataType<T> type(final Identifier id,
                                                              final Function<ServerLevel, T> constructor,
                                                              final BiFunction<ServerLevel, CompoundTag, T> load,
                                                              final Function<T, CompoundTag> save) {
        return new SavedDataType<>(id, constructor::apply, level -> CompoundTag.CODEC.xmap(tag -> load.apply(level, tag), save));
    }
}
