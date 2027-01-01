package dev.dylan.trainutils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
public class LostBoxBlock extends BaseEntityBlock {
 public LostBoxBlock(Properties p){super(p);}
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return simpleCodec(LostBoxBlock::new);}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new LostBoxEntity(p,s);}
 @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){if(!l.isClientSide&&l.getBlockEntity(p) instanceof LostBoxEntity be)player.openMenu(be);return InteractionResult.sidedSuccess(l.isClientSide);}
 @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){if(!s.is(next.getBlock())&&l.getBlockEntity(p) instanceof LostBoxEntity be){Containers.dropContents(l,p,be);l.updateNeighbourForOutputSignal(p,this);}super.onRemove(s,l,p,next,moving);}
 @Override protected boolean hasAnalogOutputSignal(BlockState s){return true;}
 @Override protected int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(l.getBlockEntity(p));}
}
