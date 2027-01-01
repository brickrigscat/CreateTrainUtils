package dev.dylan.trainutils;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.*;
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
public class MachineBlock extends KineticBlock implements IBE<MachineEntity> {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public static final BooleanProperty OPEN=BlockStateProperties.OPEN;
 public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
 public final int kind;
 public MachineBlock(Properties p,int k){super(p);kind=k;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(OPEN,false).setValue(HALF,DoubleBlockHalf.LOWER));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING,OPEN,HALF);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){if(kind==4&&(c.getClickedPos().getY()>=c.getLevel().getMaxBuildHeight()-1||!c.getLevel().getBlockState(c.getClickedPos().above()).canBeReplaced(c)))return null;return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity who,ItemStack item){super.setPlacedBy(l,p,s,who,item);if(kind==3&&!l.isClientSide&&l.getBlockEntity(p) instanceof MachineEntity be)be.resize(2);if(kind==4)l.setBlock(p.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),3);}
 @Override protected BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos q){if(kind==4&&d==(s.getValue(HALF)==DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN)&&(!n.is(this)||n.getValue(HALF)==s.getValue(HALF)))return Blocks.AIR.defaultBlockState();return super.updateShape(s,d,n,l,p,q);}
 @Override public Class<MachineEntity> getBlockEntityClass(){return MachineEntity.class;}
 @Override public BlockEntityType<? extends MachineEntity> getBlockEntityType(){return MachineContent.ENTITY.get();}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return s.getValue(HALF)==DoubleBlockHalf.UPPER?null:new MachineEntity(p,s);}
 @Override public Direction.Axis getRotationAxis(BlockState s){return kind==0||kind==4?Direction.Axis.Y:s.getValue(FACING).getAxis();}
 @Override public boolean hasShaftTowards(LevelReader l,BlockPos p,BlockState s,Direction d){return kind!=2&&s.getValue(HALF)==DoubleBlockHalf.LOWER&&(kind==0?d==Direction.UP:kind==4?d==Direction.DOWN:d==s.getValue(FACING).getOpposite());}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return switch(kind){case 0->box(1,7,1,15,16,15);case 3->box(5,0,5,11,16,11);case 4->Shapes.block();default->box(1,0,1,15,15,15);};}
 @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){if(kind==4)return s.getValue(OPEN)?Shapes.empty():Shapes.or(box(7,0,0,9,16,16),box(0,0,7,16,16,9));return getShape(s,l,p,c);}
 @Override protected ItemInteractionResult useItemOn(ItemStack item,BlockState s,Level l,BlockPos p,Player who,InteractionHand hand,BlockHitResult hit){if(kind==4&&s.getValue(HALF)==DoubleBlockHalf.UPPER)p=p.below();if(l.getBlockEntity(p) instanceof MachineEntity be){if(!l.isClientSide)be.interact(who,hand);return ItemInteractionResult.sidedSuccess(l.isClientSide);}return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player who,BlockHitResult hit){if(kind==4&&s.getValue(HALF)==DoubleBlockHalf.UPPER)p=p.below();if(l.getBlockEntity(p) instanceof MachineEntity be&&!l.isClientSide)be.interact(who,InteractionHand.MAIN_HAND);return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override public void onRemove(BlockState s,Level l,BlockPos p,BlockState n,boolean moving){if(!s.is(n.getBlock())&&l.getBlockEntity(p) instanceof MachineEntity be){be.dropStored();if(kind==3)be.clearMast();}super.onRemove(s,l,p,n,moving);}
 @Override protected boolean isSignalSource(BlockState s){return kind==3;}
 @Override protected int getSignal(BlockState s,BlockGetter l,BlockPos p,Direction d){return kind==3&&s.getValue(OPEN)?15:0;}
 // Sneaking bypasses normal block-use callbacks. Handle Create's wrench path explicitly.
 @Override public InteractionResult onWrenched(BlockState s,net.minecraft.world.item.context.UseOnContext c){return kind==3?adjustSignal(c,c.getClickedPos()):super.onWrenched(s,c);}
 @Override public InteractionResult onSneakWrenched(BlockState s,net.minecraft.world.item.context.UseOnContext c){return kind==3?adjustSignal(c,c.getClickedPos()):super.onSneakWrenched(s,c);}
 public static InteractionResult adjustSignal(net.minecraft.world.item.context.UseOnContext c,BlockPos base){var player=c.getPlayer();if(player==null||!player.mayBuild())return InteractionResult.PASS;var l=c.getLevel();if(!(l.getBlockEntity(base) instanceof MachineEntity be)||be.kind()!=3)return InteractionResult.PASS;if(!l.isClientSide)be.interact(player,c.getHand());return InteractionResult.sidedSuccess(l.isClientSide);}
}
