package com.hlysine.create_connected.datagen.advancements;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedList;
import java.util.List;

public class CCTriggers {

    private static final List<SimpleCCTrigger> TRIGGERS = new LinkedList<>();

    static SimpleCCTrigger addSimple(String id) {
        SimpleCCTrigger trigger = new SimpleCCTrigger(id);
        TRIGGERS.add(trigger);
        return trigger;
    }

    public static void register(RegisterEvent event) {
        event.register(Registries.TRIGGER_TYPE, helper -> TRIGGERS.forEach(trigger -> helper.register(trigger.getId(), trigger)));
    }
}
