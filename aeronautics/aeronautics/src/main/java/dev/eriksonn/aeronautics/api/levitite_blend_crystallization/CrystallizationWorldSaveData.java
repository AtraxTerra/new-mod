package dev.eriksonn.aeronautics.api.levitite_blend_crystallization;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.ryanhcode.sable.compat.TagSavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class CrystallizationWorldSaveData extends SavedData {
	public static final SavedDataType<CrystallizationWorldSaveData> TYPE = TagSavedData.type(
			Aeronautics.path("levitite_data"), CrystallizationWorldSaveData::new, CrystallizationWorldSaveData::load, CrystallizationWorldSaveData::save);

	private final ServerLevel level;

	private CrystallizationWorldSaveData(final ServerLevel level) {
		this.level = level;
	}

	private static CrystallizationWorldSaveData load(final ServerLevel level, final CompoundTag tag) {
		LevititeCrystallizerManager.loadData(tag, level);
		return new CrystallizationWorldSaveData(level);
	}

	private CompoundTag save() {
		final ListTag list = new ListTag();
		LevititeCrystallizerManager.saveData(list, this.level);

		final CompoundTag tag = new CompoundTag();
		tag.put("Levitite Manager Data", list);
		return tag;
	}

	public static CrystallizationWorldSaveData get(final ServerLevel level) {
		return level.getChunkSource().getDataStorage().computeIfAbsent(TYPE);
	}
}
