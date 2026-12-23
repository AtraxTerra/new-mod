package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;

@FunctionalInterface
public interface Submission {
    void submit(PoseStack ms, SubmitNodeCollector collector);
}
