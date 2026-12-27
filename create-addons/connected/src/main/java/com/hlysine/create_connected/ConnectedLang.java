package com.hlysine.create_connected;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Texts of this mod. It is used on both sides: the builders of Create only exist on the client, see
 * {@link com.hlysine.create_connected.client.ConnectedClientLang}.
 */
public final class ConnectedLang {

    private ConnectedLang() {
    }

    public static String asId(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    public static MutableComponent translateDirect(String key, Object... args) {
        return Component.translatable(CreateConnected.MODID + "." + key, args);
    }

    public static List<Component> translatedOptions(String prefix, String... keys) {
        List<Component> result = new ArrayList<>(keys.length);
        for (String key : keys)
            result.add(translateDirect((prefix != null ? prefix + "." : "") + key));
        return result;
    }
}
