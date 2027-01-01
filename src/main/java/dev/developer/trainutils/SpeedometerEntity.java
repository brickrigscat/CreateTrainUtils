package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class SpeedometerEntity extends BlockEntity {
 public SpeedometerEntity(BlockPos p,BlockState s){super(SpeedometerMovement.ENTITY.get(),p,s);}
}
