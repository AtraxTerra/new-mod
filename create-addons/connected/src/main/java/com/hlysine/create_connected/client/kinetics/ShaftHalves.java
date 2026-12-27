package com.hlysine.create_connected.client.kinetics;

import com.hlysine.create_connected.content.ISplitShaftBlockEntity;
import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.transmission.SplitShaftBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the shafts that stick out of a block do: clutches, gearboxes and batteries turn each of them on its own.
 */
final class ShaftHalves {

    private ShaftHalves() {
    }

    static boolean has(KineticBlockEntity be, BlockState state, Direction face) {
        return state.getBlock() instanceof IRotate rotate && rotate.hasShaftTowards(be.getLevel(), be.getBlockPos(), state, face);
    }

    static float speed(KineticBlockEntity be, Direction face) {
        float speed = be.getSpeed();
        if (speed == 0)
            return 0;
        if (be instanceof SplitShaftBlockEntity split)
            return speed * split.getRotationSpeedModifier(face);
        if (be instanceof ISplitShaftBlockEntity split)
            return speed * split.getRotationSpeedModifier(face);
        return speed;
    }
}
