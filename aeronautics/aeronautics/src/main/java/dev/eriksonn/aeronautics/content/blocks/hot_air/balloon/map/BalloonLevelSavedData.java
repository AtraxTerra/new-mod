package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map;

import com.mojang.serialization.Codec;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.Balloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.ServerBalloon;
import dev.ryanhcode.sable.compat.TagSavedData;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.List;

public class BalloonLevelSavedData extends SavedData {

    private static final String BALLOONS = "aeronautics_unloaded_balloons";
    public static final Codec<List<SavedBalloon>> CODEC = Codec.list(SavedBalloon.CODEC);
    public static final SavedDataType<BalloonLevelSavedData> TYPE = TagSavedData.type(
            Aeronautics.path("unloaded_balloons"), BalloonLevelSavedData::new, BalloonLevelSavedData::load, BalloonLevelSavedData::save);

    private final ServerLevel level;

    private BalloonLevelSavedData(final ServerLevel level) {
        this.level = level;
    }

    private static BalloonLevelSavedData load(final ServerLevel level, final CompoundTag tag) {
        if (tag.contains(BALLOONS)) {
            CODEC.parse(NbtOps.INSTANCE, tag.getListOrEmpty(BALLOONS))
                    .ifSuccess(BalloonMap.MAP.get(level).getUnloadedBalloons()::addAll);
        }

        return new BalloonLevelSavedData(level);
    }

    public static BalloonLevelSavedData get(final ServerLevel level) {
        return level.getChunkSource().getDataStorage().computeIfAbsent(TYPE);
    }

    private CompoundTag save() {
        final BalloonMap map = BalloonMap.MAP.get(this.level);

        final List<SavedBalloon> list = new ObjectArrayList<>(map.getUnloadedBalloons());
        for (final Balloon balloon : map.getBalloons()) {
            list.add(BalloonMap.saveBalloon((ServerBalloon) balloon));
        }

        final CompoundTag tag = new CompoundTag();
        CODEC.encodeStart(NbtOps.INSTANCE, list).ifSuccess(data -> tag.put(BALLOONS, data));
        return tag;
    }
}
