package dev.ryanhcode.sable.neoforge.mixin.compatibility.crankshaft;

import dev.engine_room.flywheel.impl.visualization.storage.ShaderLightVisualStorage;
import dev.ryanhcode.sable.neoforge.mixinterface.compatibility.crankshaft.ShaderLightVisualStorageExtension;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The shaders light what is in an embedding by its place in the level, but visuals only ask for the sections of the
 * plot, which leaves them black.
 */
@Mixin(value = ShaderLightVisualStorage.class, remap = false)
public abstract class ShaderLightVisualStorageMixin implements ShaderLightVisualStorageExtension {

    @Shadow
    @Final
    private LongSet sections;

    @Unique
    private LongSet sable$subLevelSections = LongSets.EMPTY_SET;

    @Shadow
    public abstract void markDirty();

    @Override
    public void sable$setSubLevelSections(final LongSet sections) {
        if (!sections.equals(this.sable$subLevelSections)) {
            this.sable$subLevelSections = sections;
            this.markDirty();
        }
    }

    @Override
    public LongSet sable$getSubLevelSections() {
        return this.sable$subLevelSections;
    }

    @Inject(method = "sections", at = @At(value = "FIELD", target = "Ldev/engine_room/flywheel/impl/visualization/storage/ShaderLightVisualStorage;isDirty:Z", opcode = Opcodes.PUTFIELD))
    private void sable$addSubLevelSections(final CallbackInfoReturnable<LongSet> cir) {
        this.sections.addAll(this.sable$subLevelSections);
    }
}
