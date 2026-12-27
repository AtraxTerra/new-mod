package com.hlysine.create_connected.content.kineticbattery;

import java.util.Locale;
import java.text.NumberFormat;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.MutableComponent;
import com.hlysine.create_connected.ConnectedLang;
import com.hlysine.create_connected.registries.CCDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;


import static com.hlysine.create_connected.content.kineticbattery.KineticBatteryBlockEntity.*;

public class KineticBatteryBlockItem extends BlockItem {
    public static final int BAR_COLOR = 0x5555FF;

    public KineticBatteryBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getBatteryLevel(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.round(13.0F * Mth.clamp(getBatteryLevel(stack) / getMaxBatteryLevel(), 0, 1));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    public static double getBatteryLevel(ItemStack stack) {
        return stack.getOrDefault(CCDataComponents.KINETIC_BATTERY_CHARGE, 0.0);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        double batteryLevel = getBatteryLevel(stack);
        tooltip.accept(ConnectedLang.translateDirect("battery.charge")
                .withStyle(ChatFormatting.GRAY)
                .append(" ")
                .append(barComponent(getCrudeBatteryLevel(batteryLevel, 20), 20)));
        tooltip.accept(Component.literal(" ")
                .append(Component.literal(suHours(batteryLevel)).withStyle(ChatFormatting.BLUE))
                .append(Component.literal(" / ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(suHours(getMaxBatteryLevel()) + " ")
                        .append(ConnectedLang.translateDirect("generic.unit.su_hours"))
                        .withStyle(ChatFormatting.DARK_GRAY)));
    }

    /**
     * The charge is stored in stress units for a tick.
     */
    public static String suHours(double batteryLevel) {
        NumberFormat format = NumberFormat.getInstance(Locale.ROOT);
        format.setMaximumFractionDigits(2);
        return format.format(batteryLevel / 3600 / 20);
    }

    public static MutableComponent barComponent(int level, int maxValue) {
        return Component.empty()
                .append(Component.literal("|".repeat(level)).withStyle(ChatFormatting.DARK_GREEN))
                .append(Component.literal("|".repeat(Math.max(0, maxValue - level))).withStyle(ChatFormatting.DARK_RED));
    }
}
