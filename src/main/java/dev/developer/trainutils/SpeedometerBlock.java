package dev.dylan.trainutils;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
public class SpeedometerBlock extends BaseEntityBlock implements IWrenchable {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final BooleanProperty KMH=BooleanProperty.create("kmh");
 public SpeedometerBlock(Properties p){super(p.noOcclusion());registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(KMH,false));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return simpleCodec(SpeedometerBlock::new);}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,KMH);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new SpeedometerEntity(p,s);}
 @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public InteractionResult onWrenched(BlockState s,UseOnContext c){if(!c.getLevel().isClientSide)c.getLevel().setBlock(c.getClickedPos(),s.cycle(KMH),3);return InteractionResult.SUCCESS;}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return switch(s.getValue(FACING)){case SOUTH->box(2,2,11,14,14,16);case EAST->box(11,2,2,16,14,14);case WEST->box(0,2,2,5,14,14);default->box(2,2,0,14,14,5);};}
}
