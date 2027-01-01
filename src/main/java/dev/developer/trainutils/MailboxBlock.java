package dev.dylan.trainutils;
import net.minecraft.core.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.entity.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.phys.shapes.*;
public class MailboxBlock extends LostBoxBlock {
 public MailboxBlock(Properties p){super(p);}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new MailboxEntity(p,s);}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.or(box(6,0,6,10,8,10),box(2,7,2,14,16,14));}
}
