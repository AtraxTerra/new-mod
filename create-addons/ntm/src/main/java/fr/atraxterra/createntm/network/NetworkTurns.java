package fr.atraxterra.createntm.network;

import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.RelativeSide;
import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.core.definitions.AEBlockEntities;
import com.mojang.logging.LogUtils;
import com.zurrtum.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Locale;
import java.util.function.UnaryOperator;

/**
 * AE2 never turns its own blocks: carried by a contraption or a vehicle which lands turned, a drive looks the wrong way and a storage bus lets
 * go of its chest. The blocks have an orientation of their own, and the parts on a cable are kept by side.
 */
public final class NetworkTurns {
    private static final Logger LOGGER = LogUtils.getLogger();

    private NetworkTurns() {
    }

    static void register() {
        MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS.register(AEBlockEntities.CABLE_BUS.get(),
            (cable, transform) -> turnParts(cable, transform::rotateFacing));
    }

    /** What {@code BlockState.rotate} does for the blocks of AE2. */
    public static BlockState rotate(BlockState state, Rotation rotation) {
        IOrientationStrategy strategy = IOrientationStrategy.get(state);
        if (!strategy.getProperties().isEmpty()) {
            BlockOrientation before = BlockOrientation.get(strategy, state);
            state = strategy.setOrientation(state, rotation.rotate(before.getSide(RelativeSide.FRONT)), rotation.rotate(before.getSide(RelativeSide.TOP)));
        }
        if (state.hasProperty(PatternProviderBlock.PUSH_DIRECTION)) {
            Direction push = state.getValue(PatternProviderBlock.PUSH_DIRECTION).getDirection();
            if (push != null) {
                state = state.setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.fromDirection(rotation.rotate(push)));
            }
        }
        return state;
    }

    /** The cables of a vehicle which was put down turned. */
    public static void moved(ServerLevel level, Iterable<BlockPos> blocks, UnaryOperator<BlockPos> transform, Rotation rotation) {
        if (rotation != Rotation.NONE) {
            for (BlockPos block : blocks) {
                turnParts(level.getBlockEntity(transform.apply(block)), rotation::rotate);
            }
        }
    }

    private static void turnParts(@Nullable BlockEntity cable, UnaryOperator<Direction> turn) {
        if (!(cable instanceof CableBusBlockEntity) || cable.getLevel() == null) {
            return;
        }
        HolderLookup.Provider registries = cable.getLevel().registryAccess();
        CompoundTag before = cable.saveCustomOnly(registries);
        CompoundTag after = before.copy();
        for (Direction side : Direction.values()) {
            after.remove(side.getSerializedName());
            after.remove(facade(side));
        }
        for (Direction side : Direction.values()) {
            Direction to = turn.apply(side);
            move(before, side.getSerializedName(), after, to.getSerializedName());
            move(before, facade(side), after, facade(to));
        }
        if (after.equals(before)) {
            return;
        }
        try (ProblemReporter.ScopedCollector problems = new ProblemReporter.ScopedCollector(cable.problemPath(), LOGGER)) {
            cable.loadCustomOnly(TagValueInput.create(problems, registries, after));
        }
        cable.setChanged();
    }

    private static void move(CompoundTag from, String key, CompoundTag to, String name) {
        Tag part = from.get(key);
        if (part != null) {
            to.put(name, part);
        }
    }

    /** The name AE2 saves a facade under. */
    private static String facade(Direction side) {
        String name = side.getSerializedName();
        return "facade" + name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }
}
