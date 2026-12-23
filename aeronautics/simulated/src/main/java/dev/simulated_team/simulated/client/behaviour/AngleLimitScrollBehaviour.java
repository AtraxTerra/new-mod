package dev.simulated_team.simulated.client.behaviour;

import net.minecraft.world.phys.Vec3;
import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import dev.simulated_team.simulated.data.SimLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The angle limit of torsion springs and steering wheels
 */
public class AngleLimitScrollBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {

    public AngleLimitScrollBehaviour(final SmartBlockEntity be, final ValueBoxTransform slot) {
        super(SimLang.translate("torsion_spring.angle_limit").component(), be, slot);
        this.withFormatter(v -> Math.max(1, Math.abs(v)) + CreateLang.translateDirect("generic.unit.degrees").getString());
    }

    @Override
    public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
        return new ValueSettingsBoard(this.label, 360, 45, ImmutableList.of(Component.literal("\u27f3").withStyle(ChatFormatting.BOLD)), new ValueSettingsFormatter(this::formatSettings));
    }

    private MutableComponent formatSettings(final ValueSettings settings) {
        return SimLang.number(Math.max(1, Math.abs(settings.value())))
                .add(CreateLang.translateDirect("generic.unit.degrees"))
                .component();
    }

    /**
     * @return if a position in the world is on the value box of a block entity
     */
    public static boolean isHit(final SmartBlockEntity blockEntity, final Vec3 location) {
        final ScrollValueBehaviour<?, ?> behaviour = blockEntity.getBehaviour(TYPE);
        return behaviour != null && behaviour.testHit(location);
    }
}
