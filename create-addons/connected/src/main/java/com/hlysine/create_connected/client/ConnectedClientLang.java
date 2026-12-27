package com.hlysine.create_connected.client;

import com.hlysine.create_connected.CreateConnected;
import com.zurrtum.create.client.catnip.lang.Lang;
import com.zurrtum.create.client.catnip.lang.LangBuilder;
import com.zurrtum.create.client.catnip.lang.LangNumberFormat;

/**
 * Text builders for tooltips and screens.
 */
public class ConnectedClientLang extends Lang {

    public static LangBuilder builder() {
        return new LangBuilder(CreateConnected.MODID);
    }

    public static LangBuilder number(double d) {
        return builder().text(LangNumberFormat.format(d));
    }

    public static LangBuilder translate(String langKey, Object... args) {
        return builder().translate(langKey, args);
    }

    public static LangBuilder text(String text) {
        return builder().text(text);
    }
}
