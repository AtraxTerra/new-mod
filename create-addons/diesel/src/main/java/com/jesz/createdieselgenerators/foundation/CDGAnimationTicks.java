// Adapted from chaevsfe / Create Fly: Diesel Generators (https://github.com/chaevsfe/Create-Diesel-Generators)
// Based on original work from Create: Diesel Generators by George VI (https://github.com/george8188625/Create-Diesel-Generators)
// Licensed under MIT — extracted/adapted with AI assistance.
package com.jesz.createdieselgenerators.foundation;

import java.util.function.IntSupplier;

public final class CDGAnimationTicks {
    private static IntSupplier source = () -> 0;

    private CDGAnimationTicks() {
    }

    public static void bind(IntSupplier ticks) {
        source = ticks;
    }

    public static int get() {
        return source.getAsInt();
    }
}
