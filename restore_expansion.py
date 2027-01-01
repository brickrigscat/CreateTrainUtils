from pathlib import Path
p=Path(__file__).parent/'src/main/java/dev/dylan/trainutils'
f=p/'AddedContent.java'; s=f.read_text()
s=s.replace('public static void init() {}','public static void init() { TerraExpansion.init(); }')
s=s.replace('new Block(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD))','new PaintedPlanksBlock(BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.WOOD))')
s=s.replace('DeferredBlock<Block> TRAIN_SPEEDOMETER','DeferredBlock<SpeedometerBlock> TRAIN_SPEEDOMETER').replace('"train_speedometer", () -> new Block(', '"train_speedometer", () -> new SpeedometerBlock(')
s=s.replace('"terra_banner", () -> new Block(', '"terra_banner", () -> new ThinDecorBlock(')
for n in ['wild_grass','wild_fern','clover_patch','lavender_patch']:
 s=s.replace(f'"{n}", () -> new Block(BlockBehaviour.Properties.of().strength(1.0f).sound(SoundType.GRASS))',f'"{n}", () -> new TerraPlantBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FERN))')
s=s.replace('output.accept(TERRA_BANNER_ITEM.get());','TerraExpansion.ITEMS.forEach(i->output.accept(i.get()));')
s=s.replace('  output.accept(MAIN_BANNER_ITEM.get());','  output.accept(TRAIN_SPEEDOMETER_ITEM.get());')
s=s.replace('  output.accept(EXTRA_BANNER_ITEM.get());','').replace('  output.accept(TRAIN_SPEEDOMETER_ITEM.get());\n  \n','')
f.write_text(s)
(p/'PaintedPlanksBlock.java').write_text('''package dev.dylan.trainutils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
public class PaintedPlanksBlock extends Block {
 public PaintedPlanksBlock(Properties p){super(p);}
 @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
  if(!(stack.getItem() instanceof DyeItem dye))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  Block target=BuiltInRegistries.BLOCK.get(TrainUtils.id(dye.getDyeColor().getName()+"_dyed_planks"));
  if(target==this)return ItemInteractionResult.SUCCESS;
  if(!level.isClientSide){level.setBlock(pos,target.defaultBlockState(),3);if(!player.getAbilities().instabuild)stack.shrink(1);level.playSound(null,pos,net.minecraft.sounds.SoundEvents.DYE_USE,net.minecraft.sounds.SoundSource.BLOCKS,1,1);}
  return ItemInteractionResult.sidedSuccess(level.isClientSide);
 }
}
''')
(p/'TerraPlantBlock.java').write_text('''package dev.dylan.trainutils;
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
''')
(p/'TerraExpansion.java').write_text('''package dev.dylan.trainutils;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.*;
public final class TerraExpansion {
 public static final List<DeferredItem<BlockItem>> ITEMS=new ArrayList<>();
 public static final Map<String,DeferredBlock<? extends Block>> BLOCKS=new LinkedHashMap<>();
 public static void init(){}
 static {
  for(String tree:new String[]{"maple","ginkgo","willow"}) {
   add(tree+"_log",()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
   add(tree+"_planks",()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
   add(tree+"_leaves",()->new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
   TreeGrower grower=new TreeGrower("trainutils_"+tree,Optional.empty(),Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,TrainUtils.id(tree+"_tree"))),Optional.empty());
   add(tree+"_sapling",()->new SaplingBlock(grower,BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
  }
 }
 private static void add(String id,java.util.function.Supplier<Block> factory){var block=TrainUtils.BLOCKS.register(id,factory);BLOCKS.put(id,block);ITEMS.add(TrainUtils.ITEMS.registerSimpleBlockItem(block));}
}
''')
