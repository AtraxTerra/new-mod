package com.ldtteam.structurize.client;

import com.ldtteam.structurize.component.CapturedBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Renders block captured by tag substitution item, used by its item definition.
 */
public class CapturedBlockSpecialRenderer implements SpecialModelRenderer<CapturedBlock>
{
    @Override
    public void submit(@Nullable final CapturedBlock replacement,
        final PoseStack poseStack,
        final SubmitNodeCollector collector,
        final int lightCoords,
        final int overlayCoords,
        final boolean hasFoil,
        final int outlineColor)
    {
        if (replacement == null)
        {
            return;
        }

        final TagSubstitutionRenderer.ReplacementState state = new TagSubstitutionRenderer.ReplacementState();
        state.extract(replacement, 0);
        state.submit(poseStack, collector, lightCoords, overlayCoords, outlineColor);
    }

    @Override
    public void getExtents(final Consumer<Vector3fc> output)
    {
        output.accept(new Vector3f(0, 0, 0));
        output.accept(new Vector3f(1, 1, 1));
    }

    @Override
    @Nullable
    public CapturedBlock extractArgument(final ItemStack stack)
    {
        final CapturedBlock replacement = CapturedBlock.readFromItemStack(stack);
        return replacement.blockState().isAir() ? null : replacement;
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<CapturedBlock>
    {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<CapturedBlock> bake(final BakingContext context)
        {
            return new CapturedBlockSpecialRenderer();
        }

        @Override
        public MapCodec<Unbaked> type()
        {
            return MAP_CODEC;
        }
    }
}
