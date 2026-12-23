package dev.simulated_team.simulated.index;

import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.zurrtum.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.blocks.portable_engine.PortableEngineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SimArmInteractions {
    private static <T extends ArmInteractionPointType> void register(final String name, final T type) {
        Registry.register(CreateRegistries.ARM_INTERACTION_POINT_TYPE, Simulated.path(name), type);
    }

    static {
        register("portable_engine", new PortableEngineType());
        register("navigation_table", new NavTableType());
    }

    public static class PortableEngineType extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(final Level level, final BlockPos pos, final BlockState state) {
            return SimBlocks.PORTABLE_ENGINES.contains(state.getBlock());
        }

        @Override
        public @Nullable ArmInteractionPoint createPoint(final Level level, final BlockPos pos, final BlockState state) {
            return new PortableEngineInteractionPoint(this, level, pos, state);
        }
    }

    public static class PortableEngineInteractionPoint extends AllArmInteractionPointTypes.DepotPoint {
        public PortableEngineInteractionPoint(final ArmInteractionPointType type, final Level level, final BlockPos pos, final BlockState state) {
            super(type, level, pos, state);
        }

        @Override
        public int countSpace(final ArmBlockEntity armBlockEntity, final ItemStack stack, final int limit) {
            final PortableEngineBlockEntity engine = this.getEngine();
            return engine != null ? insert(engine, stack, limit, true) : super.countSpace(armBlockEntity, stack, limit);
        }

        @Override
        public int insert(final ArmBlockEntity armBlockEntity, final ItemStack stack, final int limit) {
            final PortableEngineBlockEntity engine = this.getEngine();
            return engine != null ? insert(engine, stack, limit, false) : super.insert(armBlockEntity, stack, limit);
        }

        /**
         * Create Fly before 6.0.9-3 calls this one, and has neither of the two above
         */
        public ItemStack insert(final ArmBlockEntity armBlockEntity, final ItemStack stack, final boolean simulate) {
            final PortableEngineBlockEntity engine = this.getEngine();
            return engine != null ? engine.inventory.insertSlot(stack.copy(), 0, simulate) : stack;
        }

        private static int insert(final PortableEngineBlockEntity engine, final ItemStack stack, final int limit, final boolean simulate) {
            final int count = Math.min(stack.getCount(), limit);
            return count - engine.inventory.insertSlot(stack.copyWithCount(count), 0, simulate).getCount();
        }

        private @Nullable PortableEngineBlockEntity getEngine() {
            return this.cachedState.hasBlockEntity() && this.level.getBlockEntity(this.pos) instanceof final PortableEngineBlockEntity engine ? engine : null;
        }
    }

    public static class NavTableType extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(final Level level, final BlockPos pos, final BlockState state) {
            return SimBlocks.NAVIGATION_TABLE.has(state);
        }

        @Override
        public @Nullable ArmInteractionPoint createPoint(final Level level, final BlockPos pos, final BlockState state) {
            return new NavTablePoint(this, level, pos, state);
        }
    }

    public static class NavTablePoint extends AllArmInteractionPointTypes.DepotPoint {
        public NavTablePoint(final ArmInteractionPointType type, final Level level, final BlockPos pos, final BlockState state) {
            super(type, level, pos, state);
        }
    }

    public static void init() {}
}
