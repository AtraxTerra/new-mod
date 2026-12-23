package dev.simulated_team.simulated.mixin.world_presets;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.simulated_team.simulated.index.SimWorldPresets;
import dev.simulated_team.simulated.mixin_interface.PrimaryLevelDataExtension;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;

/**
 * There is no dragon in the end sea
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/SavedDataStorage;computeIfAbsent(Lnet/minecraft/world/level/saveddata/SavedDataType;)Lnet/minecraft/world/level/saveddata/SavedData;"))
    private SavedData simulated$killDragon(final SavedDataStorage storage, final SavedDataType<?> type, final Operation<SavedData> original) {
        if (type == EnderDragonFight.TYPE && storage.get(EnderDragonFight.TYPE) == null
                && ((ServerLevel) (Object) this).getServer().getWorldData() instanceof final PrimaryLevelDataExtension data && SimWorldPresets.END_SEA.id().equals(data.getPreset())) {
            storage.set(EnderDragonFight.TYPE, new EnderDragonFight(false, true, true, Optional.empty(), 0, Optional.empty(), Optional.empty(), List.of(), List.of()));
        }

        return original.call(storage, type);
    }
}
