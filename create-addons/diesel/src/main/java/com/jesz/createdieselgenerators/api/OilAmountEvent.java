// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — adapted with AI assistance.
package com.jesz.createdieselgenerators.api;

import com.jesz.createdieselgenerators.world.OilChunksSavedData;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.Event;

import java.util.List;

/**
 * How much crude oil an untouched chunk holds, asked by the pumpjacks, the oil scanner and {@code /cdg oil get}. Posted on
 * {@link net.neoforged.neoforge.common.NeoForge#EVENT_BUS}, on the server; the same chunk may be asked many times, and must
 * always get the same answer. It stands for the {@code CDGEvents.oilAmount} of KubeJS, which has no version for 26.2.
 *
 * <p>Once a chunk has been pumped, or given an amount with {@link OilChunksSavedData#setChunkOilAmount}, the event is not
 * posted for it any more.
 */
public class OilAmountEvent extends Event {
    private final ServerLevel level;
    private final ChunkPos chunk;
    private int amount;

    public OilAmountEvent(ServerLevel level, ChunkPos chunk, int amount) {
        this.level = level;
        this.chunk = chunk;
        this.amount = amount;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public ChunkPos getChunk() {
        return chunk;
    }

    /** The biomes of the chunk, between the heights 60 and 110. Looked up at each call. */
    public List<Holder<Biome>> getBiomes() {
        return OilChunksSavedData.getBiomesInChunk(level, chunk);
    }

    /** In mB. From {@code Infinite oil chunk threshold} of the config on, the chunk never runs dry. */
    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = Math.max(0, amount);
    }
}
