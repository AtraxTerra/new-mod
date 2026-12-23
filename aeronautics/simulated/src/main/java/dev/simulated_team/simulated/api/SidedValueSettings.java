package dev.simulated_team.simulated.api;

import net.minecraft.core.Direction;

/**
 * A scroll value behaviour whose value depends on the side that is changed. Create does not hand the side over when it
 * applies new settings, so it is told beforehand.
 */
public interface SidedValueSettings {
    void setSettingsSide(Direction side);
}
