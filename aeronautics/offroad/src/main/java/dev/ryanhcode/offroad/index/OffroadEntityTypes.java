package dev.ryanhcode.offroad.index;

import dev.simulated_team.simulated.registrate.core.EntityBuilder;
import com.zurrtum.create.content.contraptions.ControlledContraptionEntity;
import com.zurrtum.create.client.content.contraptions.render.ControlledContraptionEntityRenderer;
import com.zurrtum.create.client.content.contraptions.render.ControlledContraptionVisual;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.registrate.core.EntityEntry;
import dev.ryanhcode.offroad.Offroad;
import dev.ryanhcode.offroad.content.entities.BoreheadContraptionEntity;
import net.minecraft.world.entity.MobCategory;

public class OffroadEntityTypes {

    private static final SimulatedRegistrate REGISTRATE = Offroad.getRegistrate();

    public static final EntityEntry<BoreheadContraptionEntity> BOREHEAD_CONTRAPTION_ENTITY =
            REGISTRATE.entity("borehead_contraption_entity", BoreheadContraptionEntity::new, MobCategory.MISC)
                    .visual(() -> ControlledContraptionVisual::new)
                    .renderer(() -> (EntityBuilder.RendererFactory<ControlledContraptionEntity>) ControlledContraptionEntityRenderer::new)
                    .transform((builder) -> builder.properties(b -> b
                            .clientTrackingRange(20)
                            .updateInterval(40)
                            .sized(1, 1)
                            .eyeHeight(0)
                            .fireImmune()))
                    .register();

    public static void init() {

    }

}
