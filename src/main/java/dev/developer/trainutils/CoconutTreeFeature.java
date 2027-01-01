package dev.dylan.trainutils;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
public class CoconutTreeFeature extends Feature<NoneFeatureConfiguration> {
 public CoconutTreeFeature(){super(NoneFeatureConfiguration.CODEC);}
 @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c){return grow(c.level(),c.origin(),6+c.random().nextInt(3));}
 public static boolean grow(WorldGenLevel l,BlockPos p,int height){var ground=l.getBlockState(p.below());if(!ground.is(net.minecraft.tags.BlockTags.DIRT)&&!ground.is(Blocks.SAND))return false;if(p.getY()+height+2>=l.getMaxBuildHeight())return false;
 for(int y=0;y<=height+1;y++)for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){if(y<height-2&&(x!=0||z!=0))continue;var s=l.getBlockState(p.offset(x,y,z));if(!s.isAir()&&!s.is(net.minecraft.tags.BlockTags.LEAVES)&&!s.is(NextContent.SAPLING.get()))return false;}
 for(int y=0;y<height;y++)l.setBlock(p.above(y),Blocks.JUNGLE_LOG.defaultBlockState(),3);
 for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++){if(Math.abs(x)+Math.abs(z)>4)continue;int y=height-(Math.max(Math.abs(x),Math.abs(z))==3?1:0);var at=p.offset(x,y,z);if(l.getBlockState(at).isAir())l.setBlock(at,NextContent.LEAVES.get().defaultBlockState().setValue(LeavesBlock.DISTANCE,Math.min(6,Math.abs(x)+Math.abs(z)+1)),3);}
 l.setBlock(p.above(height+1),NextContent.LEAVES.get().defaultBlockState().setValue(LeavesBlock.DISTANCE,2),3);return true;}
}
