package dev.dylan.trainutils;
import java.util.*;
import com.simibubi.create.Create;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.trains.entity.*;
import com.simibubi.create.content.trains.graph.*;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
/** Opt-in QA fixture, never installed in normal gameplay. */
public final class NativeSpeedFixture {
 public static volatile Train train; public static volatile double target=.25;
 public static void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event){if(train!=null){train.speed=target;train.manualTick=true;}}
 public static void create(ServerLevel level,ServerPlayer viewer){
  var origin=viewer.blockPosition().offset(0,3,0);var graph=new TrackGraph();var up=new Vec3(0,1,0);
  var a=new TrackNode(new TrackNodeLocation(new Vec3(origin.getX()-64,origin.getY(),origin.getZ())).in(level),100001,up);
  var b=new TrackNode(new TrackNodeLocation(new Vec3(origin.getX()+128,origin.getY(),origin.getZ())).in(level),100002,up);graph.addNode(a);graph.addNode(b);
  var edge=new TrackEdge(a,b,null,TrackMaterial.ANDESITE);graph.putConnection(a,b,edge);graph.putConnection(b,a,new TrackEdge(b,a,null,TrackMaterial.ANDESITE));
  var front=new TravellingPoint(a,b,edge,65,false);var back=new TravellingPoint(a,b,edge,63,false);
  var bogey=new CarriageBogey(AllBlocks.SMALL_BOGEY.get(),false,new CompoundTag(),front,back);var carriage=new Carriage(bogey,null,0);
  var t=new Train(UUID.randomUUID(),viewer.getUUID(),graph,new ArrayList<>(List.of(carriage)),new ArrayList<>(),true,0);
  var c=new CarriageContraption(Direction.EAST);c.anchor=BlockPos.ZERO;c.bounds=new AABB(-1,0,-2,2,4,3);
  for(int x=-1;x<=1;x++)for(int z=-2;z<=2;z++){var p=new BlockPos(x,1,z);c.getBlocks().put(p,new StructureBlockInfo(p,net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(),null));}
  c.getBlocks().put(BlockPos.ZERO,new StructureBlockInfo(BlockPos.ZERO,AllBlocks.SMALL_BOGEY.get().defaultBlockState(),null));
  var meter=new BlockPos(0,2,0);var state=AddedContent.TRAIN_SPEEDOMETER.get().defaultBlockState();var be=new SpeedometerEntity(meter,state);var info=new StructureBlockInfo(meter,state,be.saveWithFullMetadata(level.registryAccess()));c.getBlocks().put(meter,info);c.getActors().add(org.apache.commons.lang3.tuple.MutablePair.of(info,null));
  Create.RAILWAYS.trackNetworks.put(graph.id,graph);Create.RAILWAYS.addTrain(t);Create.RAILWAYS.sync.sendFullGraphTo(graph,viewer);
  net.createmod.catnip.platform.CatnipServices.NETWORK.sendToClient(viewer,new AddTrainPacket(t));
  carriage.setContraption(level,c);carriage.manageEntities(level);target=.25;train=t;
 }
}
