package dev.dylan.trainutils;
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
