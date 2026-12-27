package com.hlysine.create_connected.content.kineticbridge;

import com.hlysine.create_connected.ClientHandle;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class KineticBridgeBlockItem extends BlockItem {

    public KineticBridgeBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        InteractionResult result = super.place(ctx);
        if (result == InteractionResult.FAIL && ctx.getLevel().isClientSide())
            ClientHandle.INSTANCE.showKineticBridgeBounds((KineticBridgeBlock) getBlock(), ctx);
        return result;
    }

}
