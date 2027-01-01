package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
public class FurnitureBlock extends Block implements com.simibubi.create.content.equipment.wrench.IWrenchable {
 private final VoxelShape shape;
 public FurnitureBlock(Properties p,boolean rack){super(p.noOcclusion());VoxelShape result=Shapes.empty();if(rack){result=Shapes.or(box(0,13,1,16,15,3),box(0,13,13,16,15,15));for(int x=0;x<16;x+=3)result=Shapes.or(result,box(x,13,3,x+1,14,13));}else result=Shapes.or(box(0,11,0,16,13,16),box(6,0,6,10,11,10),box(3,0,3,13,2,13));shape=result;}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return shape;}
}
