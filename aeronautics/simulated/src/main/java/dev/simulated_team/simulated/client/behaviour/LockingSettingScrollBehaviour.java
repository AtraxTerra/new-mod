package dev.simulated_team.simulated.client.behaviour;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingBlockEntity;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingBlockEntity.LockingSetting;
import net.minecraft.network.chat.Component;

public class LockingSettingScrollBehaviour extends ScrollOptionBehaviour<LockingSetting> {

    public LockingSettingScrollBehaviour(final SwivelBearingBlockEntity be) {
        super(Icon.class, setting -> Icon.values()[setting.ordinal()], Component.translatable(Simulated.MOD_ID + ".scroll_option.swivel_default_locked"), be, new SwivelBearingValueBox(be::isValidForOptionPanel));
    }

    /**
     * TODO: separate icon for the locked settings
     */
    private enum Icon implements INamedIconOptions {
        LOCKED_ALWAYS(AllIcons.I_CONFIG_LOCKED, "swivel_default_always_locked"),
        LOCKED_DEFAULT(AllIcons.I_CONFIG_LOCKED, "swivel_default_locked"),
        UNLOCKED_DEFAULT(AllIcons.I_CONFIG_UNLOCKED, "swivel_default_unlocked"),
        UNLOCKED_ALWAYS(AllIcons.I_CONFIG_UNLOCKED, "swivel_default_always_unlocked");

        private final AllIcons icon;
        private final String translationKey;

        Icon(final AllIcons icon, final String name) {
            this.icon = icon;
            this.translationKey = Simulated.MOD_ID + ".generic." + name;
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
