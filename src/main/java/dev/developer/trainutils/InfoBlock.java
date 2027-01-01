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
public class InfoBlock extends BaseEntityBlock implements com.simibubi.create.content.equipment.wrench.IWrenchable {
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;public final boolean counter;
 public InfoBlock(Properties p,boolean counter){super(p);this.counter=counter;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return simpleCodec(p->new InfoBlock(p,counter));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new InfoEntity(p,s);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,NextContent.INFO_ENTITY.get(),InfoEntity::tick);}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){if(counter)return box(0,0,0,16,2,16);return switch(s.getValue(FACING)){case NORTH->box(0,0,0,16,16,6);case SOUTH->box(0,0,10,16,16,16);case EAST->box(10,0,0,16,16,16);default->box(0,0,0,6,16,16);};}
 @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return counter?Shapes.empty():getShape(s,l,p,c);}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity entity,ItemStack stack){if(entity instanceof Player player&&l.getBlockEntity(p) instanceof InfoEntity be){be.owner=player.getUUID();be.changed();if(!counter&&!l.isClientSide)be.refresh();}}
 private InteractionResult interact(Level l,BlockPos p,Player player){if(l.getBlockEntity(p) instanceof InfoEntity be&&!l.isClientSide){if(player.isShiftKeyDown()&&(com.simibubi.create.AllItems.WRENCH.isIn(player.getMainHandItem())||com.simibubi.create.AllItems.WRENCH.isIn(player.getOffhandItem()))&&be.editor(player)){if(counter)be.entries=0;else be.clearLinks();be.changed();player.displayClientMessage(net.minecraft.network.chat.Component.literal(counter?"Passenger counter reset.":"Board links cleared."),true);}else{if(counter)player.displayClientMessage(net.minecraft.network.chat.Component.literal("Passenger entries: "+be.entries),false);else{be.refresh();for(String line:be.lines)player.displayClientMessage(net.minecraft.network.chat.Component.literal(line),false);}}}return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){return interact(l,p,player);}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){if(stack.is(NextContent.LINKER.get()))return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;interact(l,p,player);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
 @Override public InteractionResult onSneakWrenched(BlockState s,net.minecraft.world.item.context.UseOnContext c){return c.getPlayer()==null?InteractionResult.PASS:interact(c.getLevel(),c.getClickedPos(),c.getPlayer());}
 @Override public InteractionResult onWrenched(BlockState s,net.minecraft.world.item.context.UseOnContext c){return c.getPlayer()==null?InteractionResult.PASS:interact(c.getLevel(),c.getClickedPos(),c.getPlayer());}
}
