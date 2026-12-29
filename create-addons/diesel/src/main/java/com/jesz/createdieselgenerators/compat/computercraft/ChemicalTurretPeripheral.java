// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.compat.computercraft;

import com.jesz.createdieselgenerators.content.turret.ChemicalTurretBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.util.Mth;

/** A turret aimed and fired by a program, under the names of the official mod. */
public final class ChemicalTurretPeripheral implements IPeripheral {
    private final ChemicalTurretBlockEntity turret;

    ChemicalTurretPeripheral(ChemicalTurretBlockEntity turret) {
        this.turret = turret;
    }

    @Override
    public String getType() {
        return "CDG_ChemicalTurret";
    }

    @Override
    public Object getTarget() {
        return turret;
    }

    @Override
    public boolean equals(IPeripheral other) {
        return other instanceof ChemicalTurretPeripheral peripheral && peripheral.turret == turret;
    }

    @LuaFunction
    public float getHorizontalRotation() {
        return turret.targetedHorizontalRotation;
    }

    @LuaFunction
    public float getVerticalRotation() {
        return turret.targetedVerticalRotation;
    }

    @LuaFunction(mainThread = true)
    public void setHorizontalRotation(int v) {
        turret.targetedHorizontalRotation = v;
        turret.sync = true;
    }

    @LuaFunction(mainThread = true)
    public void setVerticalRotation(int v) {
        turret.targetedVerticalRotation = Mth.clamp(v, -50, 11);
        turret.sync = true;
    }

    @LuaFunction(mainThread = true)
    public void spray() {
        turret.shootNextTick = true;
        turret.sync = true;
    }
}
