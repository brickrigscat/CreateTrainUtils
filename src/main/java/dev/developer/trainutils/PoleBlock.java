package dev.dylan.trainutils;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
public class PoleBlock extends Block {
 public static final IntegerProperty POWER=BlockStateProperties.POWER;
 public PoleBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(POWER,0));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(POWER);}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(6,0,6,10,16,10);}
 @Override protected boolean isSignalSource(BlockState s){return true;}
 // Vanilla queries DOWN when reading the source immediately below a receiver.
 @Override protected int getSignal(BlockState s,BlockGetter l,BlockPos p,Direction side){return side==Direction.DOWN?s.getValue(POWER):0;}
 @Override protected int getDirectSignal(BlockState s,BlockGetter l,BlockPos p,Direction side){return getSignal(s,l,p,side);}
 @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){if(!l.isClientSide)l.scheduleTick(p,this,1);}
 @Override protected void neighborChanged(BlockState s,Level l,BlockPos p,Block b,BlockPos from,boolean moving){if(!l.isClientSide)l.scheduleTick(p,this,1);}
 @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random){int value=l.getSignal(p.below(),Direction.DOWN);if(value!=s.getValue(POWER)){l.setBlock(p,s.setValue(POWER,value),3);l.updateNeighborsAt(p.above(),this);}}
}
