package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.*;
public class ThinDecorBlock extends Block implements com.simibubi.create.content.equipment.wrench.IWrenchable {
 private static final VoxelShape PANEL=box(0,0,7,16,16,9);
 public ThinDecorBlock(BlockBehaviour.Properties props){super(props.noOcclusion());}
 @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c){return PANEL;}
 @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c){return PANEL;}
}
