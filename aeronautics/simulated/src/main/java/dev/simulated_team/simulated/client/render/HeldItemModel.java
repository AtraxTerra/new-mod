package dev.simulated_team.simulated.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * An item drawn by code. The transforms of the item come from a json model.
 */
public final class HeldItemModel implements ItemModel, SpecialModelRenderer<HeldItemModel.Argument> {

    private final ModelRenderProperties properties;
    private final Renderer renderer;

    private HeldItemModel(final ModelRenderProperties properties, final Renderer renderer) {
        this.properties = properties;
        this.renderer = renderer;
    }

    public static MapCodec<Unbaked> codec(final Identifier transforms, final Renderer renderer) {
        final MapCodec<Unbaked>[] codec = new MapCodec[1];
        codec[0] = MapCodec.unit(() -> new Unbaked(transforms, renderer, codec[0]));
        return codec[0];
    }

    @Override
    public void update(final ItemStackRenderState state, final ItemStack stack, final ItemModelResolver resolver, final ItemDisplayContext context, @Nullable final ClientLevel level, @Nullable final ItemOwner owner, final int seed) {
        state.appendModelIdentityElement(this);
        state.setAnimated();

        final ItemStackRenderState.LayerRenderState layer = state.newLayer();
        this.properties.applyToLayer(layer, context);
        layer.setExtents(() -> new Vector3fc[]{new Vector3f(), new Vector3f(1.0F)});
        layer.setupSpecialModel(this, new Argument(stack, context));
    }

    @Override
    public void submit(final Argument argument, final PoseStack ms, final SubmitNodeCollector collector, final int light, final int overlay, final boolean foil, final int outline) {
        final RecordedGeometry geometry = new RecordedGeometry();
        ms.pushPose();
        ms.translate(0.5F, 0.5F, 0.5F);
        this.renderer.render(argument.stack(), argument.context(), ms, geometry, light);
        ms.popPose();
        geometry.submit(new PoseStack(), collector);
    }

    @Override
    public void getExtents(final Consumer<Vector3fc> output) {
        output.accept(new Vector3f());
        output.accept(new Vector3f(1.0F));
    }

    @Override
    public Argument extractArgument(final ItemStack stack) {
        return new Argument(stack, ItemDisplayContext.NONE);
    }

    /**
     * Draws a model around its center
     */
    public static void partial(final PartialModel model, final RenderType type, final PoseStack ms, final MultiBufferSource buffer, final int light) {
        CachedBuffers.partial(model, Blocks.AIR.defaultBlockState())
                .translate(-0.5F, -0.5F, -0.5F)
                .light(light)
                .renderInto(ms.last(), buffer.getBuffer(type));
    }

    @FunctionalInterface
    public interface Renderer {
        void render(ItemStack stack, ItemDisplayContext context, PoseStack ms, MultiBufferSource buffer, int light);
    }

    public record Argument(ItemStack stack, ItemDisplayContext context) {
    }

    public record Unbaked(Identifier transforms, Renderer renderer, MapCodec<Unbaked> type) implements ItemModel.Unbaked {
        @Override
        public void resolveDependencies(final Resolver resolver) {
            resolver.markDependency(this.transforms);
        }

        @Override
        public ItemModel bake(final ItemModel.BakingContext context, final Matrix4fc transformation) {
            final ModelBaker baker = context.blockModelBaker();
            final ResolvedModel model = baker.getModel(this.transforms);
            return new HeldItemModel(ModelRenderProperties.fromResolvedModel(baker, model, model.getTopTextureSlots()), this.renderer);
        }
    }
}
