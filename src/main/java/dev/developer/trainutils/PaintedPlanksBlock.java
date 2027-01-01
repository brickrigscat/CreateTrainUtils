package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public class PaintedPlanksBlock extends Block implements com.simibubi.create.content.equipment.wrench.IWrenchable {
 public PaintedPlanksBlock(Properties p){super(p);}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
  if(!(stack.getItem() instanceof DyeItem dye))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  Block target=BuiltInRegistries.BLOCK.get(TrainUtils.id(dye.getDyeColor().getName()+"_dyed_planks"));
  if(target==this)return ItemInteractionResult.SUCCESS;
  if(!level.isClientSide){level.setBlock(pos,target.defaultBlockState(),3);if(!player.getAbilities().instabuild)stack.shrink(1);level.playSound(null,pos,net.minecraft.sounds.SoundEvents.DYE_USE,net.minecraft.sounds.SoundSource.BLOCKS,1,1);}
  return ItemInteractionResult.sidedSuccess(level.isClientSide);
 }
}
