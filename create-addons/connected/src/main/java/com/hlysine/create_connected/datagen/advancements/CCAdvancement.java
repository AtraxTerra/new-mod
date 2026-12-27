package com.hlysine.create_connected.datagen.advancements;

import com.hlysine.create_connected.CreateConnected;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * An advancement which is awarded by the code of this mod. The advancement itself is a data file.
 */
public class CCAdvancement implements Awardable {

    private final SimpleCCTrigger builtinTrigger;
    private final String id;

    CCAdvancement(String id) {
        this.id = id;
        this.builtinTrigger = CCTriggers.addSimple(id + "_builtin");
    }

    @Override
    public boolean isAlreadyAwardedTo(Player player) {
        if (!(player instanceof ServerPlayer sp))
            return true;
        AdvancementHolder advancement = sp.level().getServer()
                .getAdvancements()
                .get(CreateConnected.asResource(id));
        if (advancement == null)
            return true;
        return sp.getAdvancements()
                .getOrStartProgress(advancement)
                .isDone();
    }

    @Override
    public void awardTo(Player player) {
        if (player instanceof ServerPlayer sp)
            builtinTrigger.trigger(sp);
    }
}
