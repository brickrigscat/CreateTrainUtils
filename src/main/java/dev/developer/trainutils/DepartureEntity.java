package dev.dylan.trainutils;
import java.util.List;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.content.trains.observer.TrackObserver;
import com.simibubi.create.content.trains.graph.EdgePointType;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
public class DepartureEntity extends SmartBlockEntity {
 public TrackTargetingBehaviour<TrackObserver> edgePoint;
 public boolean occupied;
 public long pulseUntil;
 public DepartureEntity(BlockPos p,BlockState s){super(TrainUtils.DEPARTURE_ENTITY.get(),p,s);}
 @Override public void addBehaviours(List<BlockEntityBehaviour> list){list.add(edgePoint=new TrackTargetingBehaviour<>(this,EdgePointType.OBSERVER));}
 @Override public void tick(){super.tick();if(level==null||level.isClientSide)return;var observer=edgePoint.getEdgePoint();if(observer==null){occupied=false;updateOutput();return;}sample(observer.isActivated());}
 public void sample(boolean present){if(level==null||level.isClientSide)return;if(present)pulseUntil=0;else if(occupied)pulseUntil=level.getGameTime()+20;occupied=present;updateOutput();setChanged();}
 private void updateOutput(){boolean on=level.getGameTime()<pulseUntil;if(getBlockState().getValue(DepartureBlock.POWERED)!=on){level.setBlock(worldPosition,getBlockState().setValue(DepartureBlock.POWERED,on),3);level.updateNeighborsAt(worldPosition,getBlockState().getBlock());}}
 @Override protected void write(CompoundTag tag,HolderLookup.Provider lookup,boolean client){super.write(tag,lookup,client);tag.putLong("PulseUntil",pulseUntil);}
 @Override protected void read(CompoundTag tag,HolderLookup.Provider lookup,boolean client){super.read(tag,lookup,client);pulseUntil=tag.getLong("PulseUntil");occupied=false;}
}
