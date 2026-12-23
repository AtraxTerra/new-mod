package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The game reads the level in one step and draws in another one. The renderers of this project draw into this in the
 * first step, and what they drew is submitted in the second.
 */
public class RecordedGeometry implements MultiBufferSource, Submission {

    private final Map<RenderType, VertexRecorder> buffers = new LinkedHashMap<>();
    private final List<Submission> submissions = new ArrayList<>();

    public void clear() {
        this.buffers.clear();
        this.submissions.clear();
    }

    @Override
    public VertexConsumer getBuffer(final RenderType type) {
        return this.buffers.computeIfAbsent(type, key -> new VertexRecorder());
    }

    @Override
    public void item(final ItemStack stack, final ItemDisplayContext context, final int light, final int overlay, final PoseStack ms, @Nullable final Level level) {
        final ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, 0);

        if (!state.isEmpty()) {
            this.submit(ms, (pose, collector) -> state.submit(pose, collector, light, overlay, 0));
        }
    }

    @Override
    public void text(final FormattedCharSequence text, final float x, final float y, final int color, final boolean shadow, final PoseStack ms, final Font.DisplayMode mode, final int background, final int light, final int outline) {
        this.submit(ms, (pose, collector) -> collector.submitText(pose, x, y, text, shadow, mode, light, color, background, outline));
    }

    @Override
    public void submit(final PoseStack ms, final Submission submission) {
        final PoseStack.Pose recorded = ms.last().copy();

        this.submissions.add((pose, collector) -> {
            pose.pushPose();
            pose.last().pose().mul(recorded.pose());
            pose.last().normal().mul(recorded.normal());
            submission.submit(pose, collector);
            pose.popPose();
        });
    }

    @Override
    public void submit(final PoseStack ms, final SubmitNodeCollector collector) {
        this.buffers.forEach((type, vertices) -> {
            if (!vertices.isEmpty()) {
                collector.submitCustomGeometry(ms, type, vertices);
            }
        });
        this.submissions.forEach(submission -> submission.submit(ms, collector));
    }
}
