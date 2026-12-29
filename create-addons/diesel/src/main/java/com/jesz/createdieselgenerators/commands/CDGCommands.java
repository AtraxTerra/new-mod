// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.commands;

import com.jesz.createdieselgenerators.world.OilChunksSavedData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class CDGCommands {
    public CDGCommands (CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cdg")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("oil")
                .then(Commands.literal("get").executes((command) -> getOilChunk(command.getSource())))
                .then(Commands.literal("locate").executes((command) -> locateOilChunk(command.getSource())))
                .then(Commands.literal("regenerate").executes((command) -> refreshOilChunk(command.getSource())))
                .then(Commands.literal("set")
                        .then(Commands.literal("infinity").executes((command) -> setOilChunkInfinite(command.getSource(), command)))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                .executes((command) -> setOilChunk(command.getSource(), command))))

                ));
    }

    private int getOilChunk(CommandSourceStack source) throws CommandSyntaxException {
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            return 0;
        ChunkPos chunkPos = ChunkPos.containing(BlockPos.containing(source.getPosition()));

        int amount = OilChunksSavedData.getChunkOilAmount(source.getLevel(), chunkPos);

        if (amount == Integer.MAX_VALUE)
            source.sendSuccess(() -> Component.literal("This oil chunk is infinite.").withStyle(ChatFormatting.GRAY), false);
        else
            source.sendSuccess(() -> Component.literal("There is ").withStyle(ChatFormatting.GRAY).append(Component.literal(String.format("%,1d", amount) + "mB").withStyle(ChatFormatting.GOLD)).append(" of Oil in this Chunk.").withStyle(ChatFormatting.GRAY), false);

        return 1;
    }

    private int refreshOilChunk(CommandSourceStack source) throws CommandSyntaxException {
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            return 0;
        ChunkPos chunkPos = ChunkPos.containing(BlockPos.containing(source.getPosition()));

        OilChunksSavedData.removeChunk(source.getLevel(), chunkPos);

        source.sendSuccess(() -> Component.literal("Refreshed this chunks oil contents").withStyle(ChatFormatting.GRAY), false);

        return 1;
    }

    private int setOilChunk(CommandSourceStack source, CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            return 0;
        ChunkPos chunkPos = ChunkPos.containing(BlockPos.containing(source.getPosition()));

        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        OilChunksSavedData.setChunkOilAmount(source.getLevel(), chunkPos, amount);
        source.sendSuccess(() -> Component.literal("Set this chunk's oil deposits to ").withStyle(ChatFormatting.GRAY).append(Component.literal(String.format("%,1d", amount) + "mB").withStyle(ChatFormatting.GOLD)), false);

        return 1;
    }

    private int setOilChunkInfinite(CommandSourceStack source, CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            return 0;
        ChunkPos chunkPos = ChunkPos.containing(BlockPos.containing(source.getPosition()));

        OilChunksSavedData.setChunkOilAmount(source.getLevel(), chunkPos, Integer.MAX_VALUE);
        source.sendSuccess(() -> Component.literal("This chunk is now infinite").withStyle(ChatFormatting.GRAY), false);

        return 1;
    }

    private int locateOilChunk(CommandSourceStack source) throws CommandSyntaxException {
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            return 0;

        new OilSearch(source).run();
        return 1;
    }

    /**
     * Port: the original walks 441 chunks due north instead of a spiral, never looking at the chunk one stands in, and does it
     * in one go: reading the biomes of chunks that do not exist yet takes the server several seconds. The chunks around are
     * looked at here, the nearest first, a few at a time in the spare time of the ticks.
     */
    private static class OilSearch implements Runnable {
        private static final int RADIUS = 10;
        private static final long STEP_NANOS = 5_000_000L;

        private final CommandSourceStack source;
        private final List<ChunkPos> chunks = new ArrayList<>();
        private int next;

        private OilSearch(CommandSourceStack source) {
            this.source = source;
            ChunkPos center = ChunkPos.containing(BlockPos.containing(source.getPosition()));
            for (int dx = -RADIUS; dx <= RADIUS; dx++)
                for (int dz = -RADIUS; dz <= RADIUS; dz++)
                    chunks.add(new ChunkPos(center.x() + dx, center.z() + dz));
            chunks.sort(Comparator.comparingInt(chunk -> {
                int dx = chunk.x() - center.x();
                int dz = chunk.z() - center.z();
                return dx * dx + dz * dz;
            }));
        }

        @Override
        public void run() {
            long end = System.nanoTime() + STEP_NANOS;
            while (next < chunks.size()) {
                ChunkPos chunk = chunks.get(next++);
                int amount = OilChunksSavedData.getChunkOilAmount(source.getLevel(), chunk);
                if (amount != 0) {
                    found(chunk, amount);
                    return;
                }
                if (System.nanoTime() > end) {
                    MinecraftServer server = source.getServer();
                    server.schedule(server.wrapRunnable(this));
                    return;
                }
            }
            source.sendFailure(Component.literal("There is no oil chunk nearby").withStyle(ChatFormatting.RED));
        }

        private void found(ChunkPos chunk, int amount) {
            int blockX = chunk.getMiddleBlockX();
            int blockZ = chunk.getMiddleBlockZ();
            source.sendSuccess(() -> Component.literal("There is oil in chunk ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(chunk.x() + " " + chunk.z())
                            .withStyle(ChatFormatting.GOLD)
                            .withStyle(style -> style.withClickEvent(new ClickEvent.SuggestCommand(
                                    "/tp @s " + blockX + " ~ " + blockZ))))
                    .append(" with ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(String.format("%,1d", amount) + "mB ")
                            .withStyle(ChatFormatting.GOLD))
                    .append(Component.literal("of oil.").withStyle(ChatFormatting.GRAY)), false);
        }
    }
}
