package dev.dylan.trainutils;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import net.minecraft.world.item.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
public class TrainSeatBlock extends SeatBlock {
 public TrainSeatBlock(Properties p){super(p,DyeColor.BROWN);}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){if(DyeColor.getColor(stack)!=null)return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;return super.useItemOn(stack,s,l,p,player,h,hit);}
}
