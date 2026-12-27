package dev.qwxon.tracks.index;

import com.zurrtum.create.client.catnip.render.SpriteShiftEntry;
import com.zurrtum.create.client.catnip.render.SpriteShifter;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * The belt of Create, twice its height to scroll. The dyed ones are made of it when the game starts, see
 * {@code assets/minecraft/atlases/blocks.json}
 */
public class TracksSpriteShifts {
    private static final SpriteShiftEntry BELT = belt("");
    private static final Map<DyeColor, SpriteShiftEntry> DYED_BELTS = new EnumMap<>(DyeColor.class);

    static {
        for (final DyeColor color : DyeColor.values()) {
            DYED_BELTS.put(color, belt("_tracks_" + color.getName()));
        }
    }

    public static SpriteShiftEntry belt(@Nullable final DyeColor color) {
        return color == null ? BELT : DYED_BELTS.get(color);
    }

    private static SpriteShiftEntry belt(final String suffix) {
        return SpriteShifter.get(create("block/belt"), create("block/belt_scroll" + suffix));
    }

    private static Identifier create(final String path) {
        return Identifier.fromNamespaceAndPath("create", path);
    }

    public static void init() {
    }
}
