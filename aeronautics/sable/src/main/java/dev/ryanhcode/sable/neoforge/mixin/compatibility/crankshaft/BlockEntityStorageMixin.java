package dev.ryanhcode.sable.neoforge.mixin.compatibility.crankshaft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visual.LightUpdatedVisual;
import dev.engine_room.flywheel.api.visualization.BlockEntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualEmbedding;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.impl.visualization.storage.BlockEntityStorage;
import dev.engine_room.flywheel.impl.visualization.storage.Storage;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.neoforge.mixinhelper.compatibility.crankshaft.SubLevelEmbedding;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft.BlockEntityStorageExtension;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft.ShaderLightVisualStorageExtension;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.Map;

/**
 * The counterpart for Crankshaft, a second Flywheel other mods draw with, of what is done to the one of Create Fly:
 * visuals of block entities in plots are created in an embedding that follows their sub-level.
 * Crankshaft rebuilds visuals on several threads, hence the locks.
 */
@Mixin(value = BlockEntityStorage.class, remap = false)
public abstract class BlockEntityStorageMixin implements BlockEntityStorageExtension {

    @Unique
    private final Map<ClientSubLevel, SubLevelEmbedding> sable$embeddings = new Object2ObjectOpenHashMap<>();

    @Shadow
    @Final
    private Long2ObjectMap<BlockEntityVisual<?>> posLookup;

    @Override
    public void sable$updateEmbeddings(final Vec3i renderOrigin) {
        final LongSet sections = new LongOpenHashSet();

        synchronized (this.sable$embeddings) {
            final Iterator<Map.Entry<ClientSubLevel, SubLevelEmbedding>> iter = this.sable$embeddings.entrySet().iterator();

            while (iter.hasNext()) {
                final Map.Entry<ClientSubLevel, SubLevelEmbedding> entry = iter.next();
                final ClientSubLevel subLevel = entry.getKey();
                final SubLevelEmbedding embedding = entry.getValue();

                if (subLevel.isRemoved()) {
                    final VisualizationManager manager = VisualizationManager.get(subLevel.getLevel());
                    if (manager != null) {
                        embedding.blockEntities().forEach(manager.blockEntities()::queueRemove);
                    }
                    embedding.embedding().delete();
                    iter.remove();
                    continue;
                }

                if (subLevel.getLatestSkyLightScale() != embedding.latestSkyLightScale()) {
                    for (final BlockEntity blockEntity : embedding.blockEntities()) {
                        if (this.posLookup.get(blockEntity.getBlockPos().asLong()) instanceof final LightUpdatedVisual visual) {
                            visual.updateLight(0.0f);
                        }
                    }
                    embedding.setLatestSkyLightScale(subLevel.getLatestSkyLightScale());
                }

                sable$updateTransforms(renderOrigin, subLevel, embedding.embedding());

                if (!embedding.blockEntities().isEmpty()) {
                    sable$addSections(sections, subLevel.boundingBox());
                }
            }
        }

        ((ShaderLightVisualStorageExtension) ((Storage<?>) (Object) this).shaderLightVisuals()).sable$setSubLevelSections(sections);
    }

    /**
     * Adds the sections in and right around the bounds of a sub-level
     */
    @Unique
    private static void sable$addSections(final LongSet sections, final BoundingBox3dc bounds) {
        final int margin = 4;
        final int maxX = SectionPos.posToSectionCoord(bounds.maxX() + margin);
        final int maxY = SectionPos.posToSectionCoord(bounds.maxY() + margin);
        final int maxZ = SectionPos.posToSectionCoord(bounds.maxZ() + margin);

        for (int x = SectionPos.posToSectionCoord(bounds.minX() - margin); x <= maxX; x++) {
            for (int y = SectionPos.posToSectionCoord(bounds.minY() - margin); y <= maxY; y++) {
                for (int z = SectionPos.posToSectionCoord(bounds.minZ() - margin); z <= maxZ; z++) {
                    sections.add(SectionPos.asLong(x, y, z));
                }
            }
        }
    }

    @Unique
    private static void sable$updateTransforms(final Vec3i renderOrigin, final ClientSubLevel subLevel, final VisualEmbedding embedding) {
        final Pose3dc pose = subLevel.renderPose();
        final Vector3dc position = pose.position();
        final Vec3i localOrigin = embedding.renderOrigin();
        final Vector3d localOffset = pose.rotationPoint().sub(localOrigin.getX(), localOrigin.getY(), localOrigin.getZ(), new Vector3d());

        final Matrix4f transform = new Matrix4f()
                .translation((float) (position.x() - renderOrigin.getX()), (float) (position.y() - renderOrigin.getY()), (float) (position.z() - renderOrigin.getZ()))
                .rotate(new Quaternionf(pose.orientation()))
                .translate((float) -localOffset.x, (float) -localOffset.y, (float) -localOffset.z);

        embedding.transforms(transform, transform.normal(new Matrix3f()));
    }

    @WrapOperation(method = "createRaw(Ldev/engine_room/flywheel/api/visualization/VisualizationContext;Lnet/minecraft/world/level/block/entity/BlockEntity;F)Ldev/engine_room/flywheel/api/visual/BlockEntityVisual;", at = @At(value = "INVOKE", target = "Ldev/engine_room/flywheel/api/visualization/BlockEntityVisualizer;createVisual(Ldev/engine_room/flywheel/api/visualization/VisualizationContext;Lnet/minecraft/world/level/block/entity/BlockEntity;F)Ldev/engine_room/flywheel/api/visual/BlockEntityVisual;"))
    private BlockEntityVisual<?> sable$createVisual(final BlockEntityVisualizer<?> instance, final VisualizationContext context, final BlockEntity blockEntity, final float partialTick, final Operation<BlockEntityVisual<?>> original) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);

        if (subLevel == null) {
            return original.call(instance, context, blockEntity, partialTick);
        }

        final VisualEmbedding embedding;
        synchronized (this.sable$embeddings) {
            SubLevelEmbedding info = this.sable$embeddings.get(subLevel);
            if (info == null) {
                info = new SubLevelEmbedding(context.createEmbedding(subLevel.getPlot().getCenterBlock()), new ObjectArrayList<>(), subLevel.getLatestSkyLightScale());
                sable$updateTransforms(context.renderOrigin(), subLevel, info.embedding());
                this.sable$embeddings.put(subLevel, info);
            }
            info.blockEntities().add(blockEntity);
            embedding = info.embedding();
        }

        return original.call(instance, embedding, blockEntity, partialTick);
    }

    @Inject(method = "remove(Lnet/minecraft/world/level/block/entity/BlockEntity;)V", at = @At("HEAD"))
    private void sable$remove(final BlockEntity blockEntity, final CallbackInfo ci) {
        final ClientSubLevel subLevel = Sable.HELPER.getContainingClient(blockEntity);

        if (subLevel != null) {
            synchronized (this.sable$embeddings) {
                final SubLevelEmbedding info = this.sable$embeddings.get(subLevel);
                if (info != null) {
                    info.blockEntities().remove(blockEntity);
                }
            }
        }
    }

    /**
     * The engine drops the embeddings when the render origin moves, right before the visuals are created again
     */
    @Inject(method = {"lambda$recreateAllPlan$0(Ldev/engine_room/flywheel/api/backend/RenderContext;)V", "invalidate()V"}, at = @At("HEAD"))
    private void sable$clearEmbeddings(final CallbackInfo ci) {
        synchronized (this.sable$embeddings) {
            this.sable$embeddings.clear();
        }
    }
}
