package com.hlysine.create_connected.content.sequencedpulsegenerator;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.sequencedpulsegenerator.instructions.Instruction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ConfigureSequencedPulseGeneratorPacket(BlockPos pos, Tag instructions) implements CustomPacketPayload {
    private static final int MAX_RANGE = 16;

    public static final Type<ConfigureSequencedPulseGeneratorPacket> TYPE = new Type<>(CreateConnected.asResource("configure_sequencer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureSequencedPulseGeneratorPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ConfigureSequencedPulseGeneratorPacket::pos,
            ByteBufCodecs.TAG, ConfigureSequencedPulseGeneratorPacket::instructions,
            ConfigureSequencedPulseGeneratorPacket::new
    );

    @Override
    public Type<ConfigureSequencedPulseGeneratorPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        Player player = context.player();
        if (player.isSpectator() || !player.mayBuild())
            return;
        if (!player.level().isLoaded(pos) || !pos.closerThan(player.blockPosition(), MAX_RANGE))
            return;
        if (!(player.level().getBlockEntity(pos) instanceof SequencedPulseGeneratorBlockEntity generator))
            return;
        if (instructions instanceof ListTag list)
            generator.setInstructions(Instruction.deserializeAll(list));
    }
}
