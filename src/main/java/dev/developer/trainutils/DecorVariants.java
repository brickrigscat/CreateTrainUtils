package dev.dylan.trainutils;
import java.util.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.*;
public final class DecorVariants {
 public static final Map<String,DeferredItem<BlockItem>> MAIN=new LinkedHashMap<>(),EXTRA=new LinkedHashMap<>();
 public static void init(){}
 static {
  for(DyeColor color:DyeColor.values()){
   add(MAIN,color.getName()+"_station_window",()->new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE)));
   add(EXTRA,color.getName()+"_hollow_bricks",()->new HollowBrickBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.STONE).noOcclusion()));
  }
  add(MAIN,"carriage_handrail",()->new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
  add(MAIN,"brass_handrail",()->new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
  add(EXTRA,"copper_hollow_bricks",()->new HollowBrickBlock(BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.COPPER).noOcclusion()));
  add(EXTRA,"platform_slab",()->new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_SLAB)));
 }
 static void add(Map<String,DeferredItem<BlockItem>> tab,String id,java.util.function.Supplier<Block> factory){var b=TrainUtils.BLOCKS.register(id,factory);tab.put(id,TrainUtils.ITEMS.registerSimpleBlockItem(b));}
}
