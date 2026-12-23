package dev.ryanhcode.sable.neoforge.platform;

import dev.ryanhcode.sable.platform.SablePlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public class SablePlatformImpl implements SablePlatform {

    /**
     * The server levels Create simulates placements in. They are found by name, as Create is optional.
     */
    private static final ClassValue<Boolean> WRAPPED_LEVEL = new ClassValue<>() {
        @Override
        protected Boolean computeValue(final Class<?> type) {
            for (Class<?> current = type; current != null; current = current.getSuperclass()) {
                if (current.getName().endsWith(".catnip.levelWrappers.WrappedServerLevel")) {
                    return true;
                }
            }
            return false;
        }
    };

    @Override
    public boolean isWrappedLevel(@Nullable final Level level) {
        return level != null && WRAPPED_LEVEL.get(level.getClass());
    }

    @Override
    public boolean isBlockstateLadder(final BlockState state, final Level level, final BlockPos pos, final LivingEntity entity) {
        return CommonHooks.isLivingOnLadder(state, level, pos, entity).isPresent();
    }
}
