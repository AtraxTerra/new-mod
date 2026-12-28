package fr.atraxterra.createntm.energy;

import fr.atraxterra.createntm.NtmRegistry;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ElectricMotorBlock extends ElectricBlock<ElectricMotorBlockEntity> {
    public ElectricMotorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    public Class<ElectricMotorBlockEntity> getBlockEntityClass() {
        return ElectricMotorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectricMotorBlockEntity> getBlockEntityType() {
        return NtmRegistry.ELECTRIC_MOTOR_ENTITY.get();
    }
}
