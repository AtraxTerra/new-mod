package dev.eriksonn.aeronautics.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingBlockEntity;
import dev.eriksonn.aeronautics.data.AeroLang;

public class ThrustDirectionScrollBehaviour extends ScrollOptionBehaviour<PropellerBearingBlockEntity.ThrustDirection> {

    public ThrustDirectionScrollBehaviour(final SmartBlockEntity be, final ValueBoxTransform slot) {
        super(Icon.class, direction -> Icon.values()[direction.ordinal()], AeroLang.translate("scroll_option.thrust_direction").component(), be, slot);
    }

    private enum Icon implements INamedIconOptions {
        RIGHT_HANDED(AllIcons.I_REFRESH, "pull_when_clockwise"),
        LEFT_HANDED(AllIcons.I_ROTATE_CCW, "push_when_clockwise");

        private final AllIcons icon;
        private final String translationKey;

        Icon(final AllIcons icon, final String name) {
            this.icon = icon;
            this.translationKey = Aeronautics.MOD_ID + ".generic." + name;
        }

        @Override
        public AllIcons getIcon() {
            return this.icon;
        }

        @Override
        public String getTranslationKey() {
            return this.translationKey;
        }
    }
}
