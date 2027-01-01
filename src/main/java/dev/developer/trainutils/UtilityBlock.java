package dev.dylan.trainutils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
public class UtilityBlock extends BaseEntityBlock {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
 public static final BooleanProperty POWERED=BlockStateProperties.POWERED;
 public UtilityBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(HALF,DoubleBlockHalf.LOWER).setValue(POWERED,false));}
 boolean security(){return this==TrainUtils.SECURITY.get();}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return simpleCodec(UtilityBlock::new);}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,HALF,POWERED);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){if(security()&&(c.getClickedPos().getY()>=c.getLevel().getMaxBuildHeight()-1||!c.getLevel().getBlockState(c.getClickedPos().above()).canBeReplaced(c)))return null;return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity placer,ItemStack stack){if(security())l.setBlock(p.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),3);if(!l.isClientSide&&placer instanceof Player player&&l.getBlockEntity(p) instanceof UtilityEntity be){be.owner=player.getUUID();be.changed();}}
 @Override protected BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos np){if(security()&&d==(s.getValue(HALF)==DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN)&&(!n.is(this)||n.getValue(HALF)==s.getValue(HALF)))return Blocks.AIR.defaultBlockState();return super.updateShape(s,d,n,l,p,np);}
 @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){if(security()&&player.isCreative())l.setBlock(s.getValue(HALF)==DoubleBlockHalf.LOWER?p.above():p.below(),Blocks.AIR.defaultBlockState(),35);return super.playerWillDestroy(l,p,s,player);}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return s.getValue(HALF)==DoubleBlockHalf.LOWER?new UtilityEntity(p,s):null;}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){return l.isClientSide?null:createTickerHelper(type,TrainUtils.UTILITY_ENTITY.get(),UtilityEntity::tick);}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return security()?Shapes.empty():Shapes.block();}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Shapes.block();}
 @Override protected boolean isSignalSource(BlockState s){return security();}
 @Override protected int getSignal(BlockState s,BlockGetter l,BlockPos p,Direction side){return security()&&s.getValue(POWERED)?15:0;}
 @Override protected int getDirectSignal(BlockState s,BlockGetter l,BlockPos p,Direction side){return getSignal(s,l,p,side);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){if(player instanceof ServerPlayer sp&&l.getBlockEntity(s.getValue(HALF)==DoubleBlockHalf.UPPER?p.below():p) instanceof UtilityEntity be)be.open(sp);return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override protected ItemInteractionResult useItemOn(ItemStack st,BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){useWithoutItem(s,l,p,player,hit);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){if(!s.is(next.getBlock())&&!l.isClientSide&&l.getBlockEntity(p) instanceof UtilityEntity be)be.dropContents();super.onRemove(s,l,p,next,moving);}
 @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
}
