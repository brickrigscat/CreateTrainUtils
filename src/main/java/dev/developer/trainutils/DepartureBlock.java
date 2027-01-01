package dev.dylan.trainutils;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
public class DepartureBlock extends Block implements IBE<DepartureEntity>,IWrenchable {
 public static final BooleanProperty POWERED=BlockStateProperties.POWERED;
 public DepartureBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(POWERED,false));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(POWERED);}
 @Override protected boolean isSignalSource(BlockState s){return true;}
 @Override protected int getSignal(BlockState s,BlockGetter l,BlockPos p,Direction d){return s.getValue(POWERED)?15:0;}
 @Override protected int getDirectSignal(BlockState s,BlockGetter l,BlockPos p,Direction d){return getSignal(s,l,p,d);}
 @Override public Class<DepartureEntity> getBlockEntityClass(){return DepartureEntity.class;}
 @Override public BlockEntityType<? extends DepartureEntity> getBlockEntityType(){return TrainUtils.DEPARTURE_ENTITY.get();}
 @Override public void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){IBE.onRemove(s,l,p,next);}
}
