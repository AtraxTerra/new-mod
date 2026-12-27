package com.hlysine.create_connected.mixin.client;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.config.CServer;
import com.zurrtum.create.client.content.schematics.client.ClientSchematicLoader;
import com.zurrtum.create.foundation.utility.CreatePaths;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Also lists the schematics in folders.
 */
@Mixin(value = ClientSchematicLoader.class, remap = false)
public class ClientSchematicLoaderMixin {
    @Shadow
    @Final
    private List<Component> availableSchematics;

    @Inject(method = "refresh()V", at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
    private void create_connected$addNestedSchematics(CallbackInfo ci) {
        create_connected$searchInFolder(CreatePaths.SCHEMATICS_DIR, 0);
    }

    @Unique
    private void create_connected$searchInFolder(Path folder, int depth) {
        try (Stream<Path> paths = Files.list(folder)) {
            for (Path path : paths.toList()) {
                if (Files.isDirectory(path)) {
                    if (depth < CServer.SchematicsNestingDepth.get() && (depth != 0 || !path.getFileName().toString().equals("uploaded")))
                        create_connected$searchInFolder(path, depth + 1);
                } else if (depth != 0 && path.getFileName().toString().endsWith(".nbt")) {
                    availableSchematics.add(Component.literal(CreatePaths.SCHEMATICS_DIR.relativize(path).toString().replace('\\', '/')));
                }
            }
        } catch (NoSuchFileException e) {
            // No Schematics created yet
        } catch (IOException e) {
            CreateConnected.LOGGER.error("Failed to list the schematics in {}", folder, e);
        }
    }
}
