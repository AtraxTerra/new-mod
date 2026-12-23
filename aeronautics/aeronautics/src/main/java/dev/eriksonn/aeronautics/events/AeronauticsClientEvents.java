package dev.eriksonn.aeronautics.events;

import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map.BalloonMap;
import dev.eriksonn.aeronautics.client.render.LevititeMotion;
import dev.eriksonn.aeronautics.util.AeroSoundDistUtil;
import dev.eriksonn.aeronautics.client.render.LevititeRenderer;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.effect.ClientBalloonEffectRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.IRenderableSection;
import org.joml.Matrix4fc;

public class AeronauticsClientEvents {

    public static void clientLevelTick(final boolean post) {
        if (post) {
            final ClientLevel level = Minecraft.getInstance().level;

            AeroSoundDistUtil.tickGlobalBurnerSound();
            LevititeMotion.tick();

            if (level != null) {
                BalloonMap.tick(level);
            }
        }
    }

    public static void afterOpaqueBlocks(final Iterable<? extends IRenderableSection> visibleSections, final Vec3 camera, final Matrix4fc view) {
        ClientBalloonEffectRenderer.render(camera, view);
        LevititeRenderer.renderBlocks(visibleSections, camera, view);
    }

    public static void afterWeather() {
        LevititeRenderer.renderGhosts();
    }
}
