package dev.simulated_team.simulated.data.advancements;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * An advancement of the data pack that the code can award. Title, icon and parent are in its json.
 */
public class SimulatedAdvancement {

    private final Identifier id;
    @Nullable
    private final SimpleSimulatedTrigger trigger;

    private SimulatedAdvancement(final Identifier id, @Nullable final SimpleSimulatedTrigger trigger) {
        this.id = id;
        this.trigger = trigger;
    }

    /**
     * An advancement that is awarded with {@link #awardTo}
     */
    public static SimulatedAdvancement create(final String modid, final String id) {
        return new SimulatedAdvancement(Identifier.fromNamespaceAndPath(modid, id), SimAdvancementTriggers.addSimple(modid, id + "_builtin"));
    }

    /**
     * An advancement which has a vanilla criterion
     */
    public static SimulatedAdvancement external(final String modid, final String id) {
        return new SimulatedAdvancement(Identifier.fromNamespaceAndPath(modid, id), null);
    }

    public boolean isAlreadyAwardedTo(final Player player) {
        if (!(player instanceof final ServerPlayer serverPlayer)) {
            return true;
        }

        final AdvancementHolder advancement = serverPlayer.level().getServer().getAdvancements().get(this.id);
        return advancement == null || serverPlayer.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    public void awardTo(final Player player) {
        if (this.isAlreadyAwardedTo(player)) {
            return;
        }

        if (this.trigger == null) {
            throw new UnsupportedOperationException("Advancement " + this.id + " uses external Triggers, it cannot be awarded directly");
        }

        this.trigger.trigger((ServerPlayer) player);
    }

    /**
     * Only attempts to award nearby players every x amount of ticks, use this when you need to award something in a method called every tick
     */
    public void awardToNearby(final BlockPos pos, final Level level, final int ticks, final double radius) {
        if (level.getGameTime() % ticks == 0) {
            this.awardToNearby(pos, level, radius);
        }
    }

    public void awardToNearby(final BlockPos pos, final Level level) {
        this.awardToNearby(pos, level, 10);
    }

    public void awardToNearby(final BlockPos pos, final Level level, final double radius) {
        for (final Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(radius))) {
            this.awardTo(player);
        }
    }
}
