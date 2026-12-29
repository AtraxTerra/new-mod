// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.mixin_interfaces;

import net.minecraft.core.BlockPos;

public interface IEntity {
    BlockPos getTurretPos();
    void setTurretPos(BlockPos pos);
}
