package dev.ryanhcode.sable.neoforge.mixin.compatibility.create.schematics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.catnip.levelWrappers.SchematicRenderLevel;
import com.zurrtum.create.client.content.schematics.client.SchematicRenderer;
import com.zurrtum.create.client.catnip.render.EntityBlockSbbBuilder;
import com.zurrtum.create.client.flywheel.lib.model.baked.ModelConsumer;
import com.zurrtum.create.client.flywheel.lib.model.baked.ModelRenderHelper;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.schematics.client.SchematicTransformation;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.create.schematics.SchematicLevelExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the sub-levels of a schematic
 */
@Mixin(SchematicRenderer.class)
public class SchematicRendererMixin {

    @Unique
    private final List<SuperByteBufferRenderState> sable$subLevelBuffers = new ArrayList<>();
    @Final
    @Shadow
    protected SchematicRenderLevel schematic;

    @Inject(method = "redraw", at = @At("TAIL"))
    private void sable$redraw(final Minecraft mc, final CallbackInfo ci) {
        this.sable$subLevelBuffers.clear();

        final BlockStateModelSet models = mc.getModelManager().getBlockStateModelSet();
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (final SchematicLevelExtension.SchematicSubLevel subLevel : ((SchematicLevelExtension) this.schematic).sable$getSubLevels()) {
            if (!(subLevel.level() instanceof final SchematicRenderLevel level)) {
                continue;
            }

            final EntityBlockSbbBuilder builder = new EntityBlockSbbBuilder();
            final ModelConsumer renderer = ModelRenderHelper.getCullHelper(builder);
            final BoundingBox bounds = level.getBounds();

            level.renderMode = true;
            BlockModelLighter.enableCaching();
            for (final BlockPos localPos : BlockPos.betweenClosed(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
                pos.setWithOffset(localPos, level.anchor);
                final BlockState state = level.getBlockState(pos);

                if (state.getRenderShape() == RenderShape.MODEL) {
                    renderer.tesselateBlock(pos.getX(), pos.getY(), pos.getZ(), level, pos, state, models.get(state), state.getSeed(pos));
                }
            }
            BlockModelLighter.clearCache();
            level.renderMode = false;

            final SuperByteBuffer buffer = builder.build();
            if (buffer.isEmpty()) {
                continue;
            }

            this.sable$subLevelBuffers.add(buffer
                    .translate((float) subLevel.position().x, (float) subLevel.position().y, (float) subLevel.position().z)
                    .rotate(new Quaternionf(subLevel.orientation()))
                    .cardinalLighting(mc.level.cardinalLighting())
                    .keepAlive()
                    .extractRenderState());
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void sable$render(final Minecraft mc, final PoseStack poseStack, final SubmitNodeCollector collector, final SchematicTransformation transformation, final CameraRenderState camera, final CallbackInfo ci) {
        for (final SuperByteBufferRenderState buffer : this.sable$subLevelBuffers) {
            buffer.submit(poseStack, collector);
        }
    }
}
