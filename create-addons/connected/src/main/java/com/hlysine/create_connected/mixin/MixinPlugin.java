package com.hlysine.create_connected.mixin;

import com.hlysine.create_connected.compat.ModMixin;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.Annotations;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Leaves out the mixins marked with {@link ModMixin} depending on the mods which are there.
 */
public class MixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        List<AnnotationNode> annotations;
        try {
            annotations = MixinService.getService().getBytecodeProvider().getClassNode(mixinClassName).visibleAnnotations;
        } catch (ClassNotFoundException | IOException e) {
            return true;
        }
        if (annotations == null)
            return true;

        for (AnnotationNode annotation : annotations) {
            if (!annotation.desc.equals(Type.getDescriptor(ModMixin.class)))
                continue;
            List<String> mods = Annotations.getValue(annotation, "mods", true);
            boolean applyIfPresent = Annotations.getValue(annotation, "applyIfPresent", Boolean.TRUE);
            if (mods.stream().anyMatch(MixinPlugin::isLoaded) != applyIfPresent)
                return false;
        }
        return true;
    }

    private static boolean isLoaded(String mod) {
        return FMLLoader.getCurrent().getLoadingModList().getModFileById(mod) != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
