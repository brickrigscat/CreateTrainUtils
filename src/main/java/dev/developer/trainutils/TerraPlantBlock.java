package dev.dylan.trainutils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
public class TerraPlantBlock extends BushBlock implements BonemealableBlock {
 public TerraPlantBlock(Properties p){super(p);}
 @Override protected MapCodec<? extends BushBlock> codec(){return simpleCodec(TerraPlantBlock::new);}
 public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return true;}
 public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s){return true;}
 public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){popResource(l,p,new ItemStack(this));}
}
