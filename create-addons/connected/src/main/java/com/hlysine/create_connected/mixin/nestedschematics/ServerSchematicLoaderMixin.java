package com.hlysine.create_connected.mixin.nestedschematics;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.config.CServer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.schematics.ServerSchematicLoader;
import com.zurrtum.create.foundation.utility.CreatePaths;
import com.zurrtum.create.foundation.utility.FilesHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Lets players upload schematics which are in folders. The folders of a player still count as one for the limits.
 */
@Mixin(value = ServerSchematicLoader.class, remap = false)
public abstract class ServerSchematicLoaderMixin {

    @Unique
    private static void create_connected$deleteEmptyFolders(Path deletedFile) throws IOException {
        Path root = CreatePaths.UPLOADED_SCHEMATICS_DIR.normalize();
        Path folder = deletedFile.normalize().getParent();
        while (folder != null && folder.startsWith(root) && !folder.equals(root) && Files.isDirectory(folder)) {
            try (Stream<Path> paths = Files.list(folder)) {
                if (paths.findAny().isPresent())
                    return;
            }
            Files.delete(folder);
            folder = folder.getParent();
        }
    }

    @Unique
    private static boolean create_connected$isNestedTooDeep(String schematic, String playerSchematicId) {
        if (Path.of(schematic).getNameCount() - 1 <= CServer.SchematicsNestingDepth.get())
            return false;
        CreateConnected.LOGGER.warn("Attempted Schematic Upload with too many nested folders: {}", playerSchematicId);
        return true;
    }

    @Unique
    private static List<Path> create_connected$listNestedFiles(Path folder) throws IOException {
        try (Stream<Path> paths = Files.walk(folder)) {
            return paths.filter(path -> !Files.isDirectory(path)).toList();
        }
    }

    @Inject(
            method = "handleNewUpload",
            at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/schematics/ServerSchematicLoader;validateSchematicSizeOnServer(Lnet/minecraft/server/level/ServerPlayer;J)Z"),
            cancellable = true
    )
    private void validateNesting(ServerPlayer player, String schematic, long size, BlockPos pos, CallbackInfo ci,
                                 @Local(ordinal = 2) String playerSchematicId) {
        if (create_connected$isNestedTooDeep(schematic, playerSchematicId))
            ci.cancel();
    }

    @ModifyExpressionValue(method = "handleNewUpload", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;count()J"))
    private long countNestedFiles(long original, @Local(ordinal = 1) Path playerPath) throws IOException {
        return create_connected$listNestedFiles(playerPath).size();
    }

    @ModifyExpressionValue(
            method = "handleNewUpload",
            at = @At(value = "INVOKE", target = "Ljava/nio/file/Files;list(Ljava/nio/file/Path;)Ljava/util/stream/Stream;"),
            slice = @Slice(
                    from = @At(value = "FIELD", target = "Lcom/zurrtum/create/infrastructure/config/CSchematics;maxSchematics:Lcom/zurrtum/create/catnip/config/ConfigBase$ConfigInt;"),
                    to = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;")
            )
    )
    private Stream<Path> listNestedFiles(Stream<Path> original, @Local(ordinal = 1) Path playerPath) throws IOException {
        original.close();
        return create_connected$listNestedFiles(playerPath).stream();
    }

    @WrapOperation(method = "handleNewUpload", at = @At(value = "INVOKE", target = "Ljava/nio/file/Files;deleteIfExists(Ljava/nio/file/Path;)Z"))
    private boolean deleteFileAndEmptyFolders(Path path, Operation<Boolean> original, @Local(ordinal = 1) Path playerPath) throws IOException {
        boolean result = original.call(path);
        create_connected$deleteEmptyFolders(path);
        // Create lists what is in there next
        FilesHelper.createFolderIfMissing(playerPath);
        return result;
    }

    @WrapOperation(method = "handleNewUpload", at = @At(value = "INVOKE", target = "Ljava/nio/file/Files;newOutputStream(Ljava/nio/file/Path;[Ljava/nio/file/OpenOption;)Ljava/io/OutputStream;"))
    private OutputStream createNestedFolders(Path path, OpenOption[] options, Operation<OutputStream> original) {
        FilesHelper.createFolderIfMissing(path.getParent());
        return original.call(path, options);
    }

    @Inject(method = "cancelUpload", at = @At(value = "INVOKE", target = "Ljava/nio/file/Files;deleteIfExists(Ljava/nio/file/Path;)Z", shift = At.Shift.AFTER))
    private void deleteEmptyFolders(String playerSchematicId, CallbackInfo ci) throws IOException {
        create_connected$deleteEmptyFolders(CreatePaths.UPLOADED_SCHEMATICS_DIR.resolve(playerSchematicId));
    }

    @Inject(method = "handleInstantSchematic", at = @At(value = "INVOKE", target = "Ljava/lang/String;endsWith(Ljava/lang/String;)Z"), cancellable = true)
    private void validateNesting(ServerPlayer player, String schematic, Level world, BlockPos pos, BlockPos bounds, CallbackInfo ci,
                                 @Local(ordinal = 2) String playerSchematicId) {
        if (create_connected$isNestedTooDeep(schematic, playerSchematicId))
            ci.cancel();
    }

    @ModifyExpressionValue(method = "tryDeleteOldestSchematic", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;"))
    private List<Path> listNestedFiles(List<Path> original, @Local(argsOnly = true) Path dir) throws IOException {
        return create_connected$listNestedFiles(dir);
    }

    @WrapOperation(method = "tryDeleteOldestSchematic", at = @At(value = "INVOKE", target = "Ljava/nio/file/Files;delete(Ljava/nio/file/Path;)V"))
    private void deleteOldestAndEmptyFolders(Path path, Operation<Void> original, @Local(argsOnly = true) Path dir) throws IOException {
        original.call(path);
        create_connected$deleteEmptyFolders(path);
        FilesHelper.createFolderIfMissing(dir);
    }
}
