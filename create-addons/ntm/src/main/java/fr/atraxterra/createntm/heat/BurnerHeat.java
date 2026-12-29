package fr.atraxterra.createntm.heat;

import com.hbm.api.tile.HeatHandler;
import com.zurrtum.create.content.processing.basin.BasinBlockEntity;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import fr.atraxterra.createntm.NtmConfig;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/**
 * A Blaze Burner of Create under a machine of NTM: it heats like a firebox, and twice as much with a Blaze Cake. The burner of
 * Diesel Generators shows its heat in the same way.
 */
public final class BurnerHeat implements HeatHandler {
    /** What a firebox can hold. */
    private static final int CAPACITY = 100_000;
    private static final int LONGEST = 20;

    public static final AttachmentType<BurnerHeat> TYPE = AttachmentType.builder(holder -> new BurnerHeat((BlockEntity) holder, 0))
        .serialize(new IAttachmentSerializer<BurnerHeat>() {
            @Override
            public BurnerHeat read(IAttachmentHolder holder, ValueInput input) {
                return new BurnerHeat((BlockEntity) holder, input.getIntOr("heat", 0));
            }

            @Override
            public boolean write(BurnerHeat heat, ValueOutput output) {
                output.putInt("heat", heat.stored);
                return heat.stored > 0;
            }
        }).build();

    private final BlockEntity burner;
    private int stored;
    private long seen = Long.MIN_VALUE;

    private BurnerHeat(BlockEntity burner, int stored) {
        this.burner = burner;
        this.stored = stored;
    }

    @Override
    public int getHeatStored() {
        this.update();
        return this.stored;
    }

    @Override
    public void setHeatStored(int heat) {
        this.update();
        this.stored = Math.max(0, heat);
        this.burner.setChanged();
    }

    /** Nothing ticks here: the machine above asks every tick, and a burner without a machine has no use for its heat. */
    private void update() {
        if (this.burner.isRemoved() || this.burner.getLevel() == null) {
            this.stored = 0;
            return;
        }
        long now = this.burner.getLevel().getGameTime();
        int ticks = this.seen == Long.MIN_VALUE ? 0 : (int) Math.clamp(now - this.seen, 0, LONGEST);
        this.seen = now;
        HeatLevel fire = BasinBlockEntity.getHeatLevelOf(this.burner.getBlockState());
        int strength = fire == HeatLevel.SEETHING ? 2 : fire.isAtLeast(HeatLevel.FADING) ? 1 : 0;
        for (int i = 0; i < ticks; i++) {
            this.stored = strength > 0 ? Math.min(CAPACITY * strength, Math.max(this.stored, this.stored + NtmConfig.get(NtmConfig.BURNER_HEAT) * strength))
                : Math.max(0, this.stored - Math.max(this.stored / 1000, 1));
        }
    }
}
