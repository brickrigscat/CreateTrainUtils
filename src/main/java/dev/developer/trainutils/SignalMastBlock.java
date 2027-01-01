package dev.dylan.trainutils;
import net.minecraft.core.*;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.level.block.state.properties.*;import net.minecraft.world.phys.shapes.*;
public class SignalMastBlock extends Block implements com.simibubi.create.content.equipment.wrench.IWrenchable{
 public static final IntegerProperty OFFSET=IntegerProperty.create("offset",1,7);
 public SignalMastBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(OFFSET,1));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(OFFSET);}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(6,0,6,10,16,10);}
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState n,boolean moving){if(!s.is(n.getBlock())&&!l.isClientSide&&l.getBlockEntity(p.below(s.getValue(OFFSET))) instanceof MachineEntity be&&!be.resizing)l.destroyBlock(be.getBlockPos(),true);super.onRemove(s,l,p,n,moving);}
 @Override public net.minecraft.world.InteractionResult onWrenched(BlockState s,net.minecraft.world.item.context.UseOnContext c){return MachineBlock.adjustSignal(c,c.getClickedPos().below(s.getValue(OFFSET)));}
 @Override public net.minecraft.world.InteractionResult onSneakWrenched(BlockState s,net.minecraft.world.item.context.UseOnContext c){return onWrenched(s,c);}
}
