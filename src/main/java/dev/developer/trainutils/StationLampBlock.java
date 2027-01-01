package dev.dylan.trainutils;
import net.minecraft.core.*;import net.minecraft.world.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.level.*;import net.minecraft.world.level.block.*;import net.minecraft.world.level.block.state.*;import net.minecraft.world.level.block.state.properties.*;import net.minecraft.world.phys.*;import net.minecraft.world.phys.shapes.*;import net.minecraft.world.item.context.BlockPlaceContext;
public class StationLampBlock extends Block{
 public static final BooleanProperty LIT=BlockStateProperties.LIT,HANGING=BlockStateProperties.HANGING;
 public StationLampBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(LIT,true).setValue(HANGING,false));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(LIT,HANGING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(HANGING,c.getClickedFace()==Direction.DOWN);}
 @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(3,0,3,13,16,13);}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player who,BlockHitResult h){if(!l.isClientSide)l.setBlock(p,s.cycle(LIT),3);return InteractionResult.sidedSuccess(l.isClientSide);}
}
