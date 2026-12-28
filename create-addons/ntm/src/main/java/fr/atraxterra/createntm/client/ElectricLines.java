package fr.atraxterra.createntm.client;

import com.hbm.api.energymk2.EnergyHandler;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** What the goggles tell of the electricity of a machine. */
final class ElectricLines {
    private ElectricLines() {
    }

    static void add(List<Component> tooltip, Component now, ChatFormatting style, EnergyHandler machine) {
        CreateLang.builder().add(Component.translatable("create_ntm.goggles.electricity")).forGoggles(tooltip);
        CreateLang.builder().add(now.copy().withStyle(style)).forGoggles(tooltip, 1);
        CreateLang.builder().add(Component.translatable("create_ntm.goggles.stored", number(machine.getPower()), number(machine.getMaxPower()))
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
    }

    static Component number(double value) {
        return CreateLang.number(value).component();
    }
}
