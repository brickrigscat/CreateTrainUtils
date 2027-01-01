package dev.dylan.trainutils;
import java.util.*;import net.minecraft.core.*;import net.minecraft.world.phys.AABB;
/** Same-facing, same-owner, completely filled rectangles. Incomplete arrangements stay independent. */
public record BoardLayout(InfoEntity anchor,List<InfoEntity> panels,int width,int height){
 public static final int MAX_WIDTH=8,MAX_HEIGHT=4,MAX_LINKS=64;
 private static BoardLayout single(InfoEntity be){return new BoardLayout(be,List.of(be),1,1);}
 public static BoardLayout of(InfoEntity be){if(be.counter()||be.getLevel()==null)return single(be);var level=be.getLevel();var facing=be.getBlockState().getValue(InfoBlock.FACING);var right=facing.getCounterClockWise();var queue=new ArrayDeque<BlockPos>();var seen=new HashSet<BlockPos>();var found=new ArrayList<InfoEntity>();queue.add(be.getBlockPos());int min=Integer.MAX_VALUE,max=Integer.MIN_VALUE,bottom=Integer.MAX_VALUE,top=Integer.MIN_VALUE;var sources=new HashSet<BlockPos>();
 while(!queue.isEmpty()){var p=queue.remove();if(!seen.add(p)||!level.hasChunkAt(p))continue;if(!(level.getBlockEntity(p) instanceof InfoEntity part)||part.counter()||part.getBlockState().getValue(InfoBlock.FACING)!=facing||!Objects.equals(part.owner,be.owner))continue;found.add(part);sources.addAll(part.links);int x=p.getX()*right.getStepX()+p.getZ()*right.getStepZ();min=Math.min(min,x);max=Math.max(max,x);bottom=Math.min(bottom,p.getY());top=Math.max(top,p.getY());if(max-min+1>MAX_WIDTH||top-bottom+1>MAX_HEIGHT||found.size()>MAX_WIDTH*MAX_HEIGHT||sources.size()>MAX_LINKS)return single(be);queue.add(p.relative(right));queue.add(p.relative(right.getOpposite()));queue.add(p.above());queue.add(p.below());}
 if(found.isEmpty()||found.size()!=(max-min+1)*(top-bottom+1))return single(be);final int left=min,upper=top;var anchor=found.stream().filter(part->{var p=part.getBlockPos();return p.getY()==upper&&p.getX()*right.getStepX()+p.getZ()*right.getStepZ()==left;}).findFirst().orElse(be);found.sort(Comparator.comparingLong(part->part.getBlockPos().asLong()));return new BoardLayout(anchor,List.copyOf(found),max-min+1,top-bottom+1);
 }
 public List<BlockPos> sources(){var result=new LinkedHashSet<BlockPos>();for(var panel:panels)result.addAll(panel.links);return new ArrayList<>(result);}
 public AABB bounds(){var box=new AABB(anchor.getBlockPos());for(var panel:panels)box=box.minmax(new AABB(panel.getBlockPos()));return box.inflate(.1);}
}
