package dev.eriksonn.aeronautics.mixin.custom_situational_music;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.eriksonn.aeronautics.api.CustomSituationalMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;

@Mixin(Minecraft.class)
public class MinecraftMixin {

	@Shadow @Nullable public LocalPlayer player;

	@Shadow @Nullable public ClientLevel level;

	@ModifyReturnValue(method = "getSituationalMusic", at = @At("RETURN"))
	private Music aeronautics$getSituationalMusic(final Music original) {
		if (this.player == null || this.level == null || !Musics.GAME.equals(original)) {
			return original;
		}

		final Music customMusic = CustomSituationalMusic.getSituationalMusic(this.level, this.player);
		return customMusic != null ? customMusic : original;
	}
}
