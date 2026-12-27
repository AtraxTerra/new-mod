package com.hlysine.create_connected.compat;

import com.hlysine.create_connected.CreateConnected;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedThrottleLeverBlock;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedThrottleLeverBlockEntity;
import com.hlysine.create_connected.content.linkedtransmitter.LinkedTransmitterItem;
import com.hlysine.create_connected.registrate.BlockEntityEntry;
import com.hlysine.create_connected.registrate.BlockEntry;
import com.hlysine.create_connected.registrate.Registrate;
import dev.simulated_team.simulated.index.SimBlocks;
import net.minecraft.world.level.block.Blocks;

/**
 * Only loaded when Create Simulated is there.
 */
public class SimCompatRegistry {
    private static final Registrate REGISTRATE = CreateConnected.getRegistrate();

    public static final BlockEntry<LinkedThrottleLeverBlock> LINKED_THROTTLE_LEVER = REGISTRATE
            .block("linked_throttle_lever", properties -> new LinkedThrottleLeverBlock(properties, () -> SimBlocks.THROTTLE_LEVER.get()))
            .initialProperties(() -> Blocks.LEVER)
            .transform(LinkedTransmitterItem.register())
            .register();

    public static final BlockEntityEntry<LinkedThrottleLeverBlockEntity> LINKED_THROTTLE_LEVER_ENTITY = REGISTRATE
            .blockEntity("linked_throttle_lever", LinkedThrottleLeverBlockEntity::new)
            .validBlocks(LINKED_THROTTLE_LEVER)
            .register();

    public static void register() {
    }
}
