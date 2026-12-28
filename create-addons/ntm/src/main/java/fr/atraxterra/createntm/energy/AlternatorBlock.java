package fr.atraxterra.createntm.energy;

import fr.atraxterra.createntm.NtmRegistry;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class AlternatorBlock extends ElectricBlock<AlternatorBlockEntity> {
    public AlternatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<AlternatorBlockEntity> getBlockEntityClass() {
        return AlternatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AlternatorBlockEntity> getBlockEntityType() {
        return NtmRegistry.ALTERNATOR_ENTITY.get();
    }
}
